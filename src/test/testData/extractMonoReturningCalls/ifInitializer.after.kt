import kotlinx.coroutines.reactive.awaitFirstOrNull
import kotlinx.coroutines.reactor.mono
import reactor.core.publisher.Mono

class Service {
    fun findName(id: String): Mono<String> = Mono.just(id)

    fun exists(name: String): Mono<Boolean> = Mono.just(name.isNotEmpty())

    fun save(id: String): Mono<Void> = Mono.empty()

    fun process(id: String, otherId: String, useOther: Boolean): Mono<String> = mono {
        (if (useOther) {
            this.findName(otherId)?.awaitFirstOrNull<String?>()
        } else {
            this.findName(id)?.awaitFirstOrNull<String?>()
        })?.let { it.uppercase() }
    }
}
