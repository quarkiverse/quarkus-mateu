package io.quarkiverse.mateu.it;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.enterprise.context.ApplicationScoped;

import io.mateu.uidl.data.IncomingFile;
import io.mateu.uidl.data.StoredFile;
import io.mateu.uidl.interfaces.FileStorage;
import io.mateu.uidl.interfaces.HttpRequest;

/**
 * Where the uploads go. Mateu looks this bean up programmatically, so ArC sees no use of it either:
 * the extension keeps it because it implements a Mateu interface.
 */
@ApplicationScoped
public class MemoryFileStorage implements FileStorage {

    private final Map<String, byte[]> files = new ConcurrentHashMap<>();

    @Override
    public StoredFile store(IncomingFile file, HttpRequest httpRequest) throws Exception {
        byte[] bytes = file.content().readAllBytes();
        String id = UUID.randomUUID().toString();
        files.put(id, bytes);
        return StoredFile.builder().id(id).name(file.name()).contentType(file.contentType()).size(bytes.length)
                .build();
    }
}
