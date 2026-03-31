load("//tools/build_defs/android:rules.bzl", "android_library")

package(
    default_applicable_licenses = ["//third_party/java/android_app/personalcontext:license"],
)

android_library(
    name = "schema",
    srcs = glob(["*.kt"]),
    visibility = [
        "//experimental/users/tjbarron/ace:__subpackages__",
        "//java/com/google/android/gmscore/integ/modules/autofill:__subpackages__",
        "//javatests/com/google/android/gmscore/integ/modules/autofill:__subpackages__",
    ],
    deps = [
        "//third_party/java/androidx/annotation",
        "//third_party/java/androidx/appsearch",
        "//third_party/java/androidx/appsearch/builtin_types",
    ],
)
