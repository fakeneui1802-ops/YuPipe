cmake_minimum_required(VERSION 3.22.1)
project("yupipe_analysis")
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

add_library(yupipe_analysis SHARED
        analyzer/audio_analysis.cpp
        analyzer/tempo_analysis.cpp
        analyzer/resampler.cpp
        analyzer/dj_filter.cpp
        jni/analysis_jni.cpp
)

target_include_directories(yupipe_analysis PRIVATE analyzer)
target_compile_options(yupipe_analysis PRIVATE -O3 -fvisibility=hidden)
target_link_options(yupipe_analysis PRIVATE "-Wl,-z,max-page-size=16384")
find_library(log-lib log)
target_link_libraries(yupipe_analysis ${log-lib})

add_library(yupipe_media SHARED
        pass/usb_pass.cpp
        pass/exclusive_pass.cpp
        pass/store_guard.cpp
)
if(DEFINED STORE_GUARD_DIR)
    target_include_directories(yupipe_media PRIVATE "${STORE_GUARD_DIR}")
    target_compile_definitions(yupipe_media PRIVATE HAS_STORE_GUARD_DATA=1)
endif()
target_compile_options(yupipe_media PRIVATE -O2 -Wall -fvisibility=hidden)
target_link_libraries(yupipe_media log dl)
target_link_options(yupipe_media PRIVATE "-Wl,-z,max-page-size=16384")
