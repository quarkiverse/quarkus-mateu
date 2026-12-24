package io.quarkiverse.mateu.it;

import java.time.Duration;

import io.mateu.uidl.annotations.Action;
import io.mateu.uidl.annotations.Button;
import io.mateu.uidl.annotations.FileUpload;
import io.mateu.uidl.annotations.Title;
import io.mateu.uidl.annotations.UI;
import io.mateu.uidl.data.LongTask;
import reactor.core.publisher.Flux;

/** A file field that uploads to the application's storage, and an action that streams its progress. */
@UI("/documents")
@Title("Documents")
public class Documents {

    @FileUpload(accept = ".txt,text/plain", maxBytes = 1024)
    String document;

    @Button
    @Action(validationRequired = false)
    Flux<?> index() {
        return LongTask.create("Indexing")
                .withProgressBar()
                .done("Indexed", "3 pages indexed")
                .run(progress -> Flux.range(1, 3)
                        .delayElements(Duration.ofMillis(50))
                        .map(page -> progress.step("Page " + page, page / 3d)));
    }
}
