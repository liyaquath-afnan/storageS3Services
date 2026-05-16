package com.afnan.storages3services.service;

import com.afnan.storages3services.dto.CreateResourceRequest;
import com.afnan.storages3services.dto.UpdateResourceRequest;
import com.afnan.storages3services.model.ResourceItem;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ResourceListServiceTest {

    private final ResourceListService resourceListService = new ResourceListService();

    @Test
    void shouldAddAndListResources() {
        ResourceItem createdResource = resourceListService.addResource(
                new CreateResourceRequest("S3 bucket", "Stores object metadata")
        );

        List<ResourceItem> resources = resourceListService.listResources();

        assertEquals(1, resources.size());
        assertEquals(createdResource, resources.get(0));
        assertEquals("S3 bucket", createdResource.name());
    }

    @Test
    void shouldUpdateAnExistingResource() {
        ResourceItem createdResource = resourceListService.addResource(
                new CreateResourceRequest("S3 bucket", "Stores object metadata")
        );

        ResourceItem updatedResource = resourceListService.updateResource(
                new UpdateResourceRequest(createdResource.id(), "Updated bucket", "Updated description")
        );

        assertEquals(createdResource.id(), updatedResource.id());
        assertEquals("Updated bucket", updatedResource.name());
        assertEquals("Updated description", updatedResource.description());
    }

    @Test
    void shouldRemoveAnExistingResource() {
        ResourceItem createdResource = resourceListService.addResource(
                new CreateResourceRequest("S3 bucket", "Stores object metadata")
        );

        ResourceItem removedResource = resourceListService.removeResource(createdResource.id());

        assertEquals(createdResource, removedResource);
        assertEquals(List.of(), resourceListService.listResources());
    }

    @Test
    void shouldRejectUnknownResourceUpdates() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> resourceListService.updateResource(new UpdateResourceRequest(99L, "Missing", "Missing"))
        );

        assertEquals(404, exception.getStatusCode().value());
    }
}
