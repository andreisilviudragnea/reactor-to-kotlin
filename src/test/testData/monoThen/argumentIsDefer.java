import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

class Service {
    Mono<Void> save(String id) {
        return Mono.empty();
    }

    Mono<Void> process(String id) {
        return save(id).then(<caret>Mono.defer(() -> save(id)));
    }
}
