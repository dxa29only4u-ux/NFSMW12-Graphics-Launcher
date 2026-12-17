#define _GNU_SOURCE
#include <jni.h>
#include <android/native_window.h>
#include <dlfcn.h>
#include <stdint.h>
#include <stdbool.h>
#include <sys/mman.h>
#include <unistd.h>

/* Reverse-engineered hooks for the supplied NFS Most Wanted v1.0.9 ARM64 library. */
#define NFSMW_NGFX_SET_QUALITY_VADDR ((uintptr_t)0x4189524u)
#define NFSMW_FPS_CAP_FUNCTION_VADDR ((uintptr_t)0x418cde0u)
#define NFSMW_FPS_CAP_DATA_VADDR ((uintptr_t)0x450cea4u)
#define NFSMW_SET_BUFFERS_GEOMETRY_GOT_VADDR ((uintptr_t)0x4508708u)

typedef void (*NgfxSetQualityFn)(int quality);
typedef int (*FpsCapFn)(void);
typedef int32_t (*SetBuffersGeometryFn)(
        ANativeWindow *window, int32_t width, int32_t height, int32_t format);

static SetBuffersGeometryFn g_original_set_buffers_geometry = NULL;
static int g_render_scale_percent = 100;

static int32_t scale_dimension(int32_t dimension, int scale_percent) {
    int64_t scaled = ((int64_t)dimension * (int64_t)scale_percent) / 100;
    if (scaled < 2) scaled = 2;
    scaled &= ~((int64_t)1);
    if (scaled < 2) scaled = 2;
    if (scaled > INT32_MAX) scaled = INT32_MAX & ~1;
    return (int32_t)scaled;
}

/*
 * The game uses format=0 for its Vulkan graphics buffer-size path.
 * CPU-drawn message/loading surfaces use format=1 and are left untouched.
 */
static int32_t hooked_set_buffers_geometry(
        ANativeWindow *window, int32_t width, int32_t height, int32_t format) {
    SetBuffersGeometryFn original = g_original_set_buffers_geometry;
    if (original == NULL) return -1;

    int scale = __atomic_load_n(&g_render_scale_percent, __ATOMIC_RELAXED);
    if (format == 0 && scale < 100 && width > 0 && height > 0) {
        width = scale_dimension(width, scale);
        height = scale_dimension(height, scale);
    }
    return original(window, width, height, format);
}

static bool install_render_scale_hook(uintptr_t load_base, int scale_percent) {
    /* Update the setting even when the hook was installed by an earlier launch. */
    __atomic_store_n(&g_render_scale_percent, scale_percent, __ATOMIC_RELAXED);

    long page_size_value = sysconf(_SC_PAGESIZE);
    if (page_size_value <= 0) return false;

    uintptr_t slot_address = load_base + NFSMW_SET_BUFFERS_GEOMETRY_GOT_VADDR;
    uintptr_t page_size = (uintptr_t)page_size_value;
    uintptr_t page_address = slot_address & ~(page_size - 1u);
    uintptr_t *slot = (uintptr_t *)slot_address;

    if (mprotect((void *)page_address, page_size, PROT_READ | PROT_WRITE) != 0) {
        return false;
    }

    uintptr_t current = __atomic_load_n(slot, __ATOMIC_ACQUIRE);
    if (current == (uintptr_t)hooked_set_buffers_geometry) {
        (void)mprotect((void *)page_address, page_size, PROT_READ);
        return g_original_set_buffers_geometry != NULL;
    }
    if (current == 0) {
        (void)mprotect((void *)page_address, page_size, PROT_READ);
        return false;
    }

    g_original_set_buffers_geometry = (SetBuffersGeometryFn)current;
    __atomic_store_n(slot, (uintptr_t)hooked_set_buffers_geometry, __ATOMIC_RELEASE);
    __sync_synchronize();

    /* This GOT slot is inside the library's GNU RELRO region after relocation. */
    (void)mprotect((void *)page_address, page_size, PROT_READ);
    return true;
}

static bool valid_render_scale(int scale_percent) {
    return scale_percent == 50 || scale_percent == 60 ||
           scale_percent == 70 || scale_percent == 75 ||
           scale_percent == 80 || scale_percent == 90 ||
           scale_percent == 100;
}

JNIEXPORT jboolean JNICALL
Java_com_nfsre_nfsmw_NativeSettings_applyNative(
        JNIEnv *env, jclass clazz, jint quality, jint fps_cap,
        jint render_scale_percent) {
    (void)env;
    (void)clazz;

    if (quality < 0 || quality > 2) return JNI_FALSE;
    if (!(fps_cap == 0 || fps_cap == 30 || fps_cap == 45 || fps_cap == 60)) {
        return JNI_FALSE;
    }
    if (!valid_render_scale(render_scale_percent)) return JNI_FALSE;

    void *game = dlopen("libnfsmw.so", RTLD_NOW);
    if (game == NULL) return JNI_FALSE;

    NgfxSetQualityFn set_quality =
            (NgfxSetQualityFn)dlsym(game, "NgfxSetQuality");
    FpsCapFn get_fps_cap = (FpsCapFn)dlsym(game, "_Z6FpsCapv");
    if (set_quality == NULL || get_fps_cap == NULL) return JNI_FALSE;

    Dl_info image_info;
    if (dladdr((void *)get_fps_cap, &image_info) == 0 ||
        image_info.dli_fbase == NULL) {
        return JNI_FALSE;
    }

    uintptr_t load_base = (uintptr_t)image_info.dli_fbase;

    /* Fail closed if the supplied v1.0.9 symbols do not match these RVAs. */
    if ((uintptr_t)set_quality - load_base != NFSMW_NGFX_SET_QUALITY_VADDR ||
        (uintptr_t)get_fps_cap - load_base != NFSMW_FPS_CAP_FUNCTION_VADDR) {
        return JNI_FALSE;
    }

    set_quality((int)quality);

    volatile int *fps_slot =
            (volatile int *)(load_base + NFSMW_FPS_CAP_DATA_VADDR);
    *fps_slot = (int)fps_cap;
    __sync_synchronize();

    bool render_hook_ok =
            install_render_scale_hook(load_base, (int)render_scale_percent);
    return (get_fps_cap() == (int)fps_cap && render_hook_ok)
            ? JNI_TRUE : JNI_FALSE;
}
