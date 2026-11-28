import kotlinx.coroutines.reactive.awaitFirstOrNull
import kotlinx.coroutines.reactor.mono
import reactor.core.publisher.Mono

class Service {
    fun findName(id: String): Mono<String> = Mono.just(id)

    fun exists(name: String): Mono<Boolean> = Mono.just(name.isNotEmpty())

    fun save(id: String): Mono<Void> = Mono.empty()

    fun process(id: String): Mono<String> = mono {
        try {
            this.findName(id).awaitFirstOrNull()
        } catch (e: IllegalStateException) {
            "none"
        }
    }
}
