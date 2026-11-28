import kotlinx.coroutines.reactive.awaitFirstOrNull
import kotlinx.coroutines.reactor.mono
import reactor.core.publisher.Mono

class Service {
    fun findName(id: String): Mono<String> = Mono.just(id)

    fun exists(name: String): Mono<Boolean> = Mono.just(name.isNotEmpty())

    fun save(id: String): Mono<Void> = Mono.empty()

    fun process(id: String): Mono<String> = mono<Nothing> {
        val let1 = this.findName(id).awaitFirstOrNull()?.let { it.uppercase() }
        if (let1?.let { it.isNotEmpty() } == true) let1 else null
    }
}
