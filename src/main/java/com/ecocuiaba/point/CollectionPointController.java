package com.ecocuiaba.point;
import com.ecocuiaba.shared.dto.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController @RequestMapping("/collection-points") @RequiredArgsConstructor @Validated
public class CollectionPointController {
    private final CollectionPointService service;
    @GetMapping public ApiResponse<List<PointResponse>> search(@RequestParam(required=false) @Size(max=150) String q,@RequestParam(required=false) Long categoryId){return ApiResponse.success(service.search(q,categoryId));}
    @GetMapping("/me") @PreAuthorize("hasRole('COMPANY')") public ApiResponse<List<PointResponse>> mine(){return ApiResponse.success(service.mine());}
    @PostMapping @PreAuthorize("hasRole('COMPANY')") public ApiResponse<PointResponse> create(@Valid @RequestBody PointRequest req){return ApiResponse.success(service.create(req));}
    @PutMapping("/{id}") @PreAuthorize("hasRole('COMPANY')") public ApiResponse<PointResponse> update(@PathVariable Long id,@Valid @RequestBody PointRequest req){return ApiResponse.success(service.update(id,req));}
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('COMPANY')") public ApiResponse<Boolean> delete(@PathVariable Long id){service.delete(id);return ApiResponse.success(true);}
}
