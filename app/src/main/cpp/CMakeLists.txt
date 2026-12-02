cmake_minimum_required(VERSION 3.22.1)
project("mixsora_native")

add_library(mixsora_native SHARED mixsora_pipeline.cpp)

find_library(log-lib log)
target_link_libraries(mixsora_native ${log-lib})
