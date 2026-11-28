import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

class Service {
    fun findName(id: String): Mono<String> = Mono.just(id)

    fun exists(name: String): Mono<Boolean> = Mono.just(name.isNotEmpty())

    fun save(id: String): Mono<Void> = Mono.empty()

    fun process(id: String): Mono<String> = findName(id).flatMapMany {
        Flux.just(it, it)
    }.next()
}
