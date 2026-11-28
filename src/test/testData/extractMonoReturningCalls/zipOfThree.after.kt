import kotlinx.coroutines.async
import kotlinx.coroutines.reactive.awaitFirstOrNull
import kotlinx.coroutines.reactor.mono
import reactor.core.publisher.Mono
import reactor.util.function.Tuple3
import reactor.util.function.Tuples

class Service {
    fun findName(id: String): Mono<String> = Mono.just(id)

    fun exists(name: String): Mono<Boolean> = Mono.just(name.isNotEmpty())

    fun save(id: String): Mono<Void> = Mono.empty()

    fun process(id: String, otherId: String, thirdId: String): Mono<Tuple3<String, String, String>> = mono<Nothing> {
        val async = async { this.findName(id).awaitFirstOrNull() }
        val await = async.await()
        val await1 = async { this.findName(otherId).awaitFirstOrNull() }.await()
        val await2 = async { this.findName(thirdId).awaitFirstOrNull() }.await()
        if (await != null && await1 != null && await2 != null) Tuples.of(await, await1, await2) else null
    }
}
