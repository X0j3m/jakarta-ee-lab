package com.x0j3m.web.jsf.ui.politicalParty;

import com.x0j3m.model.dto.politicalParty.PoliticalPartyResponseDto;
import com.x0j3m.model.dto.politician.PoliticianResponseDto;
import com.x0j3m.model.entity.PoliticalPartyEntity;
import com.x0j3m.model.entity.UserEntity;
import com.x0j3m.model.mapper.PoliticalPartyMapper;
import com.x0j3m.security.PermissionsChecker;
import com.x0j3m.service.PoliticalPartyService;
import com.x0j3m.service.PoliticianService;
import com.x0j3m.service.UserService;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.SecurityContext;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Named
@ViewScoped
public class PoliticalPartyJsfElement implements Serializable {
    @Inject
    private PoliticalPartyService politicalPartyService;
    @Inject
    private PoliticianService politicianService;
    @Inject
    private UserService userService;
    @Inject
    private SecurityContext securityContext;

    @Getter
    @Setter
    private String id;
    @Getter
    private PoliticalPartyResponseDto politicalParty;
//    @Getter
//    private List<PoliticianResponseDto> politicians;

    @Getter
    private List<UserEntity> users;

    @Getter
    @Setter
    private String filterName;
    @Getter
    @Setter
    private String filterSurname;
    @Getter
    @Setter
    private LocalDate filterBirthDate;
    @Getter
    @Setter
    private Integer filterConstituency;
    @Getter
    @Setter
    private UUID filterUserId;
    @Getter
    @Setter
    private Integer filterVersion;
    @Getter
    @Setter
    private LocalDateTime filterCreationDate;
    @Getter
    @Setter
    private LocalDateTime filterModificationDate;

//    public void init() throws IOException {
//        try {
//            PoliticalPartyEntity politicalPartyEntity = politicalPartyService.fetchById(UUID.fromString(id));
//            politicalPartyEntity.setPoliticians(politicianService.fetchAllByPartyIdEntity(politicalPartyEntity.getId()));
//            politicalParty = PoliticalPartyMapper.toDto(politicalPartyEntity);
//
//

    /// /            politicians = politicianService.fetchAllByPartyId(UUID.fromString(id));
//        } catch (Exception e) {
//            FacesContext.getCurrentInstance()
//                    .getExternalContext()
//                    .responseSendError(HttpServletResponse.SC_NOT_FOUND, "Political party not found");
//        }
//    }
    public void init() throws IOException {
        try {
            users = userService.fetchAllEntities();
            loadPartyWithFilteredPoliticians();
        } catch (Exception e) {
            FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .responseSendError(HttpServletResponse.SC_NOT_FOUND, "Political party not found");
        }
    }

    public void deletePolitician(String politicianId) {
        politicianService.deletePoliticianById(UUID.fromString(politicianId));
        loadPartyWithFilteredPoliticians();
//        PoliticalPartyEntity politicalPartyEntity = politicalPartyService.fetchById(UUID.fromString(id));
//        politicalPartyEntity.setPoliticians(politicianService.fetchAllByPartyIdEntity(politicalPartyEntity.getId()));
//        politicalParty = PoliticalPartyMapper.toDto(politicalPartyEntity);
    }

//    public String deletePolitician(String politicianId) {
//        return "/jsf/political_party__view.xhtml?id=" + this.id + "&faces-redirect=true";
//    }

    public void filter() {
        loadPartyWithFilteredPoliticians();
    }

    public void clearFilter() {
        filterName = null;
        filterSurname = null;
        filterBirthDate = null;
        filterConstituency = null;
        filterUserId = null;
        filterVersion = null;
        filterCreationDate = null;
        filterModificationDate = null;
        loadPartyWithFilteredPoliticians();
    }

    private void loadPartyWithFilteredPoliticians() {
        PoliticalPartyEntity politicalPartyEntity = politicalPartyService.fetchById(UUID.fromString(id));
        politicalPartyEntity.setPoliticians(politicianService.fetchFilteredByPartyIdEntity(
                politicalPartyEntity.getId(),
                filterName,
                filterSurname,
                filterBirthDate,
                filterConstituency,
                filterUserId,
                filterVersion,
                filterCreationDate,
                filterModificationDate
        ));
        politicalParty = PoliticalPartyMapper.toDto(politicalPartyEntity);
    }
}
