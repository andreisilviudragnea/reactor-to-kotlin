import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

class Service {
    Mono<Void> save(String id) {
        return Mono.empty();
    }

    Mono<String> process(String id) {
        return save(id).then(<caret>Mono.justOrEmpty(id));
    }
}
