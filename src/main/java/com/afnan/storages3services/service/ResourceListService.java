package com.afnan.storages3services.service;

import com.afnan.storages3services.dto.CreateResourceRequest;
import com.afnan.storages3services.dto.UpdateResourceRequest;
import com.afnan.storages3services.model.ResourceItem;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ResourceListService {

    private final ArrayList<ResourceItem> resources = new ArrayList<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public synchronized List<ResourceItem> listResources() {
        return List.copyOf(resources);
    }

    public synchronized ResourceItem addResource(CreateResourceRequest request) {
        String name = requireText(request.name(), "name");
        String description = normalizeDescription(request.description());

        ResourceItem resource = new ResourceItem(idSequence.getAndIncrement(), name, description);
        resources.add(resource);
        return resource;
    }

    public synchronized ResourceItem updateResource(UpdateResourceRequest request) {
        if (request.id() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "id is required");
        }

        int resourceIndex = findResourceIndex(request.id());
        ResourceItem existingResource = resources.get(resourceIndex);

        String updatedName = request.name() == null
                ? existingResource.name()
                : requireText(request.name(), "name");
        String updatedDescription = request.description() == null
                ? existingResource.description()
                : normalizeDescription(request.description());

        ResourceItem updatedResource = new ResourceItem(
                existingResource.id(),
                updatedName,
                updatedDescription
        );

        resources.set(resourceIndex, updatedResource);
        return updatedResource;
    }

    public synchronized ResourceItem removeResource(Long id) {
        int resourceIndex = findResourceIndex(id);
        return resources.remove(resourceIndex);
    }

    private int findResourceIndex(Long id) {
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "id is required");
        }

        for (int index = 0; index < resources.size(); index++) {
            if (resources.get(index).id().equals(id)) {
                return index;
            }
        }

        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "resource not found for id " + id);
    }

    private String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " is required");
        }

        return value.trim();
    }

    private String normalizeDescription(String value) {
        return value == null ? "" : value.trim();
    }
}
