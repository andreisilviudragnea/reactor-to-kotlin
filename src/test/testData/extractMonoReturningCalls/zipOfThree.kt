import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import reactor.util.function.Tuple3

class Service {
    fun findName(id: String): Mono<String> = Mono.just(id)

    fun exists(name: String): Mono<Boolean> = Mono.just(name.isNotEmpty())

    fun save(id: String): Mono<Void> = Mono.empty()

    fun <caret>process(id: String, otherId: String, thirdId: String): Mono<Tuple3<String, String, String>> {
        return Mono.zip(findName(id), findName(otherId), findName(thirdId))
    }
}
