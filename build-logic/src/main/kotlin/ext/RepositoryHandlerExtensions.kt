package ext

import org.gradle.api.Action
import org.gradle.api.artifacts.dsl.RepositoryHandler
import org.gradle.api.artifacts.repositories.InclusiveRepositoryContentDescriptor
import org.gradle.kotlin.dsl.maven

fun RepositoryHandler.exclusive(url: String, repoName: String? = null, filter: Action<in InclusiveRepositoryContentDescriptor>) =
    exclusiveContent {
        forRepository { maven(url) { repoName?.let { name = it } } }
        filter(filter)
    }