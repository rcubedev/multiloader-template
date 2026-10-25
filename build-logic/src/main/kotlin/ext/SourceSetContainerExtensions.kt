package ext

import org.gradle.api.NamedDomainObjectProvider
import org.gradle.api.artifacts.ConfigurationContainer
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.SourceSetContainer

fun SourceSetContainer.registerExtending(name: String, parent: NamedDomainObjectProvider<SourceSet>, configurations: ConfigurationContainer): NamedDomainObjectProvider<SourceSet> = register(name) {
    val p = parent.get()

    compileClasspath += p.output
    runtimeClasspath += p.output

    fun extend(childName: String, parentName: String) {
        if (childName !in configurations.names) return
        configurations.named(childName) {
            extendsFrom(configurations.named(parentName))
        }
    }

    extend(implementationConfigurationName, parent.get().implementationConfigurationName)
    extend(compileOnlyConfigurationName, parent.get().compileOnlyConfigurationName)
    extend(runtimeOnlyConfigurationName, parent.get().runtimeOnlyConfigurationName)
    extend(annotationProcessorConfigurationName, parent.get().annotationProcessorConfigurationName)

    //if (configurations.names.contains(compileOnlyApiConfigurationName)) {
    extend(apiConfigurationName, parent.get().apiConfigurationName)
    extend(compileOnlyApiConfigurationName, parent.get().compileOnlyApiConfigurationName)
    //}
}

//    val configurations = project.
////    compileClasspath += p.output
////    runtimeClasspath += p.output
////    compileClasspath += p.compileClasspath
////    runtimeClasspath += p.runtimeClasspath
//
//    fun configName(suffix: String): String =
//        if (name == SourceSet.MAIN_SOURCE_SET_NAME) suffix
//        else name + suffix.replaceFirstChar(Char::uppercaseChar)
//
//    fun extend(suffix: String, parentConfigName: String) {
//        val childConfigName = configName(suffix)
//        configurations.matching { it.name == childConfigName }.configureEach {
//            val child = this
//            configurations.matching { it.name == parentConfigName }.configureEach {
//                child.extendsFrom(this)
//            }
//        }
//    }
//
//    extend(implementationConfigurationName, parent.get().implementationConfigurationName)
//    extend(compileOnlyConfigurationName, parent.get().compileOnlyConfigurationName)
//    extend(runtimeOnlyConfigurationName, parent.get().runtimeOnlyConfigurationName)
//    extend(annotationProcessorConfigurationName, parent.get().annotationProcessorConfigurationName)
//
//    //if (configurations.names.contains(compileOnlyApiConfigurationName)) {
//    extend(apiConfigurationName, parent.get().apiConfigurationName)
//    extend(compileOnlyApiConfigurationName, parent.get().compileOnlyApiConfigurationName)
//    //}

//    val parentName = parent.name
//
//    fun parentConfigurationName(childName: String): String? {
//        if (!childName.startsWith(name)) return null
//
//        val suffix = childName.removePrefix(name)
//        if (suffix.isEmpty()) return null
//
//        return if (parentName == SourceSet.MAIN_SOURCE_SET_NAME) {
//            suffix.replaceFirstChar(Char::lowercaseChar)
//        } else {
//            parentName.replaceFirstChar(Char::uppercaseChar) + suffix
//        }
//    }
//
//    configurations.configureEach {
//        val configuration = this
//        val parentConfigName = parentConfigurationName(configuration.name) ?: return@configureEach
//
//        if (parentConfigName == configuration.name) return@configureEach
//
//        configurations.matching {
//            it.name == parentConfigName
//        }.configureEach {
//            configuration.extendsFrom(this)
//        }
//    }
//}
//}