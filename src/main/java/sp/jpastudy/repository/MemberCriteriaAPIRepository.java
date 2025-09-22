package sp.jpastudy.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.*;
import org.springframework.stereotype.Repository;
import sp.jpastudy.entity.Member;

import java.util.List;


//  Criteria API 사용 예제
//
//  장점: 타입 안전성, 동적 쿼리 작성 가능
//  단점: 코드가 복잡함, 가독성이 떨어짐

@Repository
public class MemberCriteriaAPIRepository {

    @PersistenceContext
    private EntityManager entityManager;

//    이름으로 회원 검색
    public List<Member> findByName(String name) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Member> query = cb.createQuery(Member.class);
        Root<Member> member = query.from(Member.class);

        query.select(member)
             .where(cb.equal(member.get("name"), name));

        return entityManager.createQuery(query).getResultList();
    }

//    나이가 특정 값보다 큰 회원 검색
    public List<Member> findByAgeGreaterThan(Integer age) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Member> query = cb.createQuery(Member.class);
        Root<Member> member = query.from(Member.class);

        query.select(member)
             .where(cb.greaterThan(member.get("age"), age))
             .orderBy(cb.asc(member.get("name")));

        return entityManager.createQuery(query).getResultList();
    }
}