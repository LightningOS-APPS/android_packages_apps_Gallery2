# LightningOS: Gradle test build only. Builds the photo editor's native filters the same
# way jni/Android.bp does for the ROM.
cmake_minimum_required(VERSION 3.22.1)
project(gallery2_jni C CXX)

set(F ${CMAKE_CURRENT_SOURCE_DIR}/../jni/filters)
add_library(jni_filtershow_filters SHARED
    ${F}/gradient.c ${F}/saturated.c ${F}/exposure.c ${F}/edge.c ${F}/contrast.c
    ${F}/hue.c ${F}/shadows.c ${F}/highlight.c ${F}/hsv.c ${F}/vibrance.c
    ${F}/geometry.c ${F}/negative.c ${F}/redEyeMath.c ${F}/fx.c ${F}/wbalance.c
    ${F}/redeye.c ${F}/bwfilter.c ${F}/tinyplanet.cc ${F}/kmeans.cc)
target_compile_options(jni_filtershow_filters PRIVATE -ffast-math -O3 -funroll-loops)
target_link_libraries(jni_filtershow_filters jnigraphics log)
