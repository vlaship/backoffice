plugins {
    id("org.graalvm.buildtools.native")
}

graalvmNative {
    binaries {
        named("main") {
            sharedLibrary.set(false)
            buildArgs.add("--enable-preview")
            mainClass.set("dev.vlaship.backoffice.App")
        }
    }
    binaries.all {
        resources.autodetect()
    }
    toolchainDetection.set(false)
}
