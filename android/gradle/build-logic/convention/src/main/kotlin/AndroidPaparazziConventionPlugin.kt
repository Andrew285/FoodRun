import org.gradle.api.Plugin
import org.gradle.api.Project

class AndroidPaparazziConventionPlugin: Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("app.cash.paparazzi")
        }
    }
}