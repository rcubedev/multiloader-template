import org.gradle.api.Action
import org.gradle.api.NamedDomainObjectProvider
import ext.exclusive as extExclusive
import org.gradle.api.artifacts.dsl.RepositoryHandler
import org.gradle.api.artifacts.repositories.InclusiveRepositoryContentDescriptor
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.SourceSetContainer

fun RepositoryHandler.exclusive(url: String, repoName: String? = null, filter: Action<in InclusiveRepositoryContentDescriptor>) =
    extExclusive(url, repoName, filter)

val SourceSetContainer.client: NamedDomainObjectProvider<SourceSet> get() = named("client")

// so build scripts don't need to import
typealias Ordering = neoforge.dependency.Ordering
