package management.motel.service.suite;

import lombok.RequiredArgsConstructor;
import management.motel.dto.request.SuiteRequest;
import management.motel.dto.request.filter.SuiteFilterRequest;
import management.motel.dto.response.SuiteResponse;
import management.motel.entity.Suite;
import management.motel.entity.SuiteStatus;
import management.motel.entity.SuiteType;
import management.motel.enums.SuiteStatusEnum;
import management.motel.mapper.SuiteMapper;
import management.motel.repository.SuiteRepository;
import management.motel.specification.SuiteSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SuiteService {

    private final SuiteRepository suiteRepository;
    private final SuiteMapper suiteMapper;
    private final ValidateSuiteService validateSuiteService;

    @Transactional(readOnly = true)
    public Page<SuiteResponse> findAll(SuiteFilterRequest filter, Pageable pageable) {
        Specification<Suite> spec = SuiteSpecification.withFilter(filter);
        return suiteRepository.findAll(spec, pageable).map(suiteMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public SuiteResponse findById(Long id) {
        Suite suite = validateSuiteService.getActiveById(id);
        return suiteMapper.toResponse(suite);
    }

    @Transactional
    public SuiteResponse create(SuiteRequest request) {
        validateSuiteService.validateNumberUnique(request.getNumber());
        SuiteType type = validateSuiteService.getTypeById(request.getTypeId());
        SuiteStatus availableStatus = validateSuiteService.getStatusByCode(SuiteStatusEnum.AVAILABLE.getCode());

        Suite suite = Suite.builder()
                .number(request.getNumber())
                .type(type)
                .hourlyRate(request.getHourlyRate())
                .overnightRate(request.getOvernightRate())
                .status(availableStatus)
                .description(request.getDescription())
                .active(true)
                .build();

        return suiteMapper.toResponse(suiteRepository.save(suite));
    }

    @Transactional
    public SuiteResponse update(Long id, SuiteRequest request) {
        Suite suite = validateSuiteService.getActiveById(id);
        validateSuiteService.validateNumberUniqueForUpdate(suite.getNumber(), request.getNumber());
        SuiteType type = validateSuiteService.getTypeById(request.getTypeId());

        suite.setNumber(request.getNumber());
        suite.setType(type);
        suite.setHourlyRate(request.getHourlyRate());
        suite.setOvernightRate(request.getOvernightRate());
        suite.setDescription(request.getDescription());

        return suiteMapper.toResponse(suiteRepository.save(suite));
    }

    @Transactional
    public SuiteResponse updateStatus(Long id, String statusCode) {
        Suite suite = validateSuiteService.getActiveById(id);
        SuiteStatus status = validateSuiteService.getStatusByCode(statusCode);

        suite.setStatus(status);
        return suiteMapper.toResponse(suiteRepository.save(suite));
    }

    @Transactional
    public void delete(Long id) {
        Suite suite = validateSuiteService.getActiveById(id);
        suite.setDeletedAt(LocalDateTime.now());
        suiteRepository.save(suite);
    }
}
