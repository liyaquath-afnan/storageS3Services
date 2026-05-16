package com.afnan.storages3services.controller;

import com.afnan.storages3services.dto.CreateResourceRequest;
import com.afnan.storages3services.dto.UpdateResourceRequest;
import com.afnan.storages3services.model.ResourceItem;
import com.afnan.storages3services.service.ResourceListService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ListResources {

    private final ResourceListService resourceListService;

    public ListResources(ResourceListService resourceListService) {
        this.resourceListService = resourceListService;
    }

    @GetMapping("/list")
    public List<ResourceItem> listResources() {
        return resourceListService.listResources();
    }

    @PostMapping("/addList")
    @ResponseStatus(HttpStatus.CREATED)
    public ResourceItem addListResources(@RequestBody CreateResourceRequest request) {
        return resourceListService.addResource(request);
    }

    @DeleteMapping("/removeList")
    public ResourceItem removeListResources(@RequestParam Long id) {
        return resourceListService.removeResource(id);
    }

    @PutMapping("/updateList")
    public ResourceItem updateListResources(@RequestBody UpdateResourceRequest request){
        return resourceListService.updateResource(request);
    }
}
