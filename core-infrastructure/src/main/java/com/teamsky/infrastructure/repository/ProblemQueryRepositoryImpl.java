package com.teamsky.infrastructure.repository;

import com.teamsky.domain.problem.entity.Problem;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ProblemQueryRepositoryImpl implements ProblemQueryRepository {

    private final EntityManager em;

    @Override
    public Optional<Problem> findRandomUnsolvedProblem(Long userId, Long chapterId, Long lastSkippedProblemId) {
        // 커버링 인덱스를 활용하기 위해 풀지 않은 문제의 ID 페이로드 조각을 최대 100개만 스캔해 조회합니다.
        // 추가로 단원(chapter_id) 필터링 조건을 결합했습니다.
        StringBuilder sql = new StringBuilder(
            "SELECT p.id FROM problems p " +
            "WHERE p.chapter_id = :chapterId " +
            "AND p.id NOT IN (" +
            "   SELECT upp.problem_id FROM user_problem_progress upp WHERE upp.user_id = :userId" +
            ") "
        );
        
        // 직전에 스킵한 문제를 쿼리단에서 제외 (Redis 연동 안 될 경우 효율적)
        if (lastSkippedProblemId != null) {
            sql.append(" AND p.id != :lastSkippedProblemId ");
        }
        
        sql.append(" LIMIT 100"); // 100개만 추출하여 메모리에서 셔플
        
        Query query = em.createNativeQuery(sql.toString());
        query.setParameter("chapterId", chapterId);
        query.setParameter("userId", userId);
        if (lastSkippedProblemId != null) {
            query.setParameter("lastSkippedProblemId", lastSkippedProblemId);
        }
        
        @SuppressWarnings("unchecked")
        List<Number> unresolvedIds = query.getResultList();
        
        if (unresolvedIds.isEmpty()) {
            return Optional.empty(); // 더이상 풀 문제가 없을 경우 Optional.empty 반환
        }
        
        // 애플리케이션 메모리 단에서 안전하게 랜덤 셔플 후 첫번째 레코드를 추출
        Collections.shuffle(unresolvedIds);
        Long selectedId = unresolvedIds.getFirst().longValue();
        
        // JPA 영속성 컨텍스트를 활용해 해당 단건 엔티티를 패치 (Fetch)
        Problem problem = em.find(Problem.class, selectedId);
        return Optional.ofNullable(problem);
    }
}
