import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import reactor.util.function.Tuple3

class Service {
    fun findName(id: String): Mono<String> = Mono.just(id)

    fun exists(name: String): Mono<Boolean> = Mono.just(name.isNotEmpty())

    fun save(id: String): Mono<Void> = Mono.empty()

    fun <caret>process(id: String): Mono<String> {
        return findName(id).map {
            if (it.isEmpty()) return@map "none"
            it.uppercase()
        }
    }
}
