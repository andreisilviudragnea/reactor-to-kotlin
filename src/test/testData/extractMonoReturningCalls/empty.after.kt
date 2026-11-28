import kotlinx.coroutines.reactor.mono
import reactor.core.publisher.Mono

class Service {
    fun findName(id: String): Mono<String> = Mono.just(id)

    fun exists(name: String): Mono<Boolean> = Mono.just(name.isNotEmpty())

    fun save(id: String): Mono<Void> = Mono.empty()

    fun process(): Mono<String> = mono<Unit> {
        (null as Nothing?)?.let { it.uppercase() }
    }
}
