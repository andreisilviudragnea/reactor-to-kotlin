import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

class Service {
    Mono<Void> save(String id) {
        return Mono.empty();
    }

    Mono<String> process(String id) {
        Mono<String> name = Mono.just(id);
        return save(id).then(<caret>name);
    }
}
