import kotlinx.coroutines.async
import kotlinx.coroutines.reactive.awaitFirstOrNull
import kotlinx.coroutines.reactor.mono
import reactor.core.publisher.Mono

class Service {
    fun findName(id: String): Mono<String> = Mono.just(id)

    fun exists(name: String): Mono<Boolean> = Mono.just(name.isNotEmpty())

    fun save(id: String): Mono<Void> = Mono.empty()

    fun process(id: String, otherId: String): Mono<String> = mono<Nothing> {
        val async = async { this.findName(id).awaitFirstOrNull() }
        val await = async.await()
        val await1 = async { this.findName(otherId).awaitFirstOrNull() }.await()
        if (await != null && await1 != null) Pair(await, await1).let { (name, otherName) -> name + otherName } else null
    }
}
