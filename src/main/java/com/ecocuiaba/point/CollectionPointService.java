package com.ecocuiaba.point;

import com.ecocuiaba.category.dto.CategoryResponse;
import com.ecocuiaba.category.entity.Category;
import com.ecocuiaba.category.repository.CategoryRepository;
import com.ecocuiaba.company.entity.Company;
import com.ecocuiaba.company.entity.CompanyCategory;
import com.ecocuiaba.company.repository.CompanyRepository;
import com.ecocuiaba.company.repository.CompanyCategoryRepository;
import com.ecocuiaba.exception.BusinessRuleException;
import com.ecocuiaba.exception.ResourceNotFoundException;
import com.ecocuiaba.shared.enums.CompanyStatus;
import com.ecocuiaba.shared.enums.LicenseStatus;
import com.ecocuiaba.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import java.util.*;

@Service @RequiredArgsConstructor
public class CollectionPointService {
    private final CollectionPointRepository points;
    private final CompanyRepository companies;
    private final CompanyCategoryRepository accepted;
    private final CategoryRepository categories;
    private final UserService users;
    private Company currentCompany(){
        return companies.findByUserId(users.getCurrentUserId()).orElseThrow(()->new BusinessRuleException("Empresa não cadastrada."));
    }
    @Transactional(readOnly=true)
    public List<PointResponse> search(String text,Long categoryId){
        String pattern="%"+(text==null?"":text.strip().toLowerCase(Locale.ROOT))+"%";
        return points.search(pattern,categoryId,CompanyStatus.APPROVED,LicenseStatus.VALID).stream().map(this::response).toList();
    }
    @Transactional(readOnly=true)
    public List<PointResponse> mine(){return points.findByCompanyIdOrderByNameAsc(currentCompany().getId()).stream().map(this::response).toList();}
    @Transactional
    public PointResponse create(PointRequest req){CollectionPoint p=new CollectionPoint();p.setCompany(currentCompany());return save(p,req);}
    @Transactional
    public PointResponse update(Long id,PointRequest req){return save(owned(id),req);}
    @Transactional
    public void delete(Long id){points.delete(owned(id));}
    private CollectionPoint owned(Long id){return points.findByIdAndCompanyId(id,currentCompany().getId()).orElseThrow(()->new ResourceNotFoundException("CollectionPoint","id",id));}
    private PointResponse save(CollectionPoint p,PointRequest req){
        Set<Long> allowed=new HashSet<>();
        for(CompanyCategory cc:accepted.findByCompanyId(p.getCompany().getId())) if(cc.isAccepted())allowed.add(cc.getCategory().getId());
        if(!allowed.containsAll(req.categoryIds()))throw new BusinessRuleException("Selecione apenas categorias aceitas pela empresa.");
        Set<Category> selected=new LinkedHashSet<>(categories.findAllById(req.categoryIds()));
        if(selected.size()!=req.categoryIds().size())throw new BusinessRuleException("Categoria não encontrada.");
        p.setName(req.name().strip());p.setAddress(req.address().strip());p.setNeighborhood(req.neighborhood().strip());p.setCity(req.city().strip());p.setPhone(req.phone());
        p.setOpeningHours(req.openingHours().strip());p.setServiceMode(req.serviceMode());p.setActive(req.active());p.getCategories().clear();p.getCategories().addAll(selected);
        return response(points.save(p));
    }
    private PointResponse response(CollectionPoint p){
        Company c=p.getCompany();
        Set<Long> allowed=new HashSet<>();
        for(CompanyCategory cc:accepted.findByCompanyId(c.getId()))if(cc.isAccepted())allowed.add(cc.getCategory().getId());
        var list=p.getCategories().stream().filter(cat->allowed.contains(cat.getId()))
            .map(cat->CategoryResponse.builder().id(cat.getId()).code(cat.getCode()).name(cat.getName()).build()).toList();
        return new PointResponse(p.getId(),c.getId(),c.getTradeName()==null||c.getTradeName().isBlank()?c.getCorporateName():c.getTradeName(),p.getName(),p.getAddress(),p.getNeighborhood(),p.getCity(),p.getPhone(),p.getOpeningHours(),p.getServiceMode(),p.isActive(),list);
    }
}
