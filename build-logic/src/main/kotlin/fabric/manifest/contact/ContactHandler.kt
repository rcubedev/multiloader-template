package fabric.manifest.contact

import manifest.ManifestDsl
import org.gradle.api.GradleException
import org.gradle.api.NamedDomainObjectContainer
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.MapProperty
import javax.inject.Inject

@ManifestDsl
abstract class ContactHandler @Inject constructor() {
    @get:Inject
    protected abstract val objects: ObjectFactory

    internal val contacts: NamedDomainObjectContainer<Contact> = objects.domainObjectContainer(Contact::class.java)

    fun entry(key: String, value: String) {
        if (key in SHARED_KEYS)
            throw GradleException("'$key' can't be set inside contacts { }. Set it with `$key = \"...\"` directly.")

        contacts.register(key) { this.value.set(value) }
    }

    fun email(value: String) = entry("email", value)

    fun irc(value: String) = entry("irc", value)

    fun discord(value: String) = entry("discord", value)

    private companion object {
        val SHARED_KEYS = setOf("homepage", "sources", "issues")
    }
}
