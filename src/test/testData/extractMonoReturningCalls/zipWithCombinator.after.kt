import kotlinx.coroutines.async
import kotlinx.coroutines.reactive.awaitFirstOrNull
import kotlinx.coroutines.reactor.mono
import reactor.core.publisher.Mono

class Service {
    fun findName(id: String): Mono<String> = Mono.just(id)

    fun exists(name: String): Mono<Boolean> = Mono.just(name.isNotEmpty())

    fun save(id: String): Mono<Void> = Mono.empty()

    fun process(id: String, otherId: String): Mono<String> = mono {
        val async = async { findName(id).awaitFirstOrNull() }
        val async1 = async { findName(otherId).awaitFirstOrNull() }
        val await = async.await()
        val await1 = async1.await()
        if (await != null && await1 != null) Pair(
            await,
            await1
        ).let { (name, otherName) -> name + otherName } else null
    }
}
