#define _GNU_SOURCE
#include <jni.h>
#include <dlfcn.h>
#include <stdint.h>

/* Reverse-engineered from libnfsmw.so in the supplied v1.0.9 APK. */
#define NFSMW_FPS_CAP_VADDR ((uintptr_t)0x450cea4u)
typedef void (*NgfxSetQualityFn)(int quality);
typedef int (*FpsCapFn)(void);

JNIEXPORT jboolean JNICALL
Java_com_nfsre_nfsmw_NativeSettings_applyNative(
        JNIEnv *env, jclass clazz, jint quality, jint fps_cap) {
    (void)env;
    (void)clazz;
    if (quality < 0 || quality > 2) return JNI_FALSE;
    if (!(fps_cap == 0 || fps_cap == 30 || fps_cap == 45 || fps_cap == 60)) return JNI_FALSE;

    void *game = dlopen("libnfsmw.so", RTLD_NOW);
    if (game == NULL) return JNI_FALSE;
    NgfxSetQualityFn set_quality = (NgfxSetQualityFn)dlsym(game, "NgfxSetQuality");
    FpsCapFn get_fps_cap = (FpsCapFn)dlsym(game, "_Z6FpsCapv");
    if (set_quality == NULL || get_fps_cap == NULL) return JNI_FALSE;

    Dl_info image_info;
    if (dladdr((void *)get_fps_cap, &image_info) == 0 || image_info.dli_fbase == NULL) return JNI_FALSE;
    set_quality((int)quality);
    uintptr_t load_base = (uintptr_t)image_info.dli_fbase;
    volatile int *fps_slot = (volatile int *)(load_base + NFSMW_FPS_CAP_VADDR);
    *fps_slot = (int)fps_cap;
    __sync_synchronize();
    return (get_fps_cap() == (int)fps_cap) ? JNI_TRUE : JNI_FALSE;
}
