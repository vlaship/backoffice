plugins {
    id("org.graalvm.buildtools.native")
}

graalvmNative {
    binaries {
        named("main") {
            sharedLibrary.set(false)
            buildArgs.add("--enable-preview")
            mainClass.set("dev.vlaship.backoffice.App")
//            imageName.set("backoffice-app")
//            buildArgs.add("--initialize-at-build-time=org.springframework")
//            buildArgs.add("-H:IncludeResources=.*.properties$")
//            buildArgs.add("-H:IncludeResources=.*.yml$")
//            buildArgs.add("-H:+ReportExceptionStackTraces")
//            buildArgs.add("--no-fallback")
//            buildArgs.add("--enable-all-security-services")
//            buildArgs.add("--install-exit-handlers")
        }
    }
    binaries.all {
        resources.autodetect()
    }
    toolchainDetection.set(false)
}
