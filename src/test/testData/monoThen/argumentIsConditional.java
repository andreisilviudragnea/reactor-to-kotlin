import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

class Service {
    Mono<Void> save(String id) {
        return Mono.empty();
    }

    Mono<Void> process(String id, boolean twice) {
        return save(id).then(<caret>twice ? save(id) : Mono.empty());
    }
}
