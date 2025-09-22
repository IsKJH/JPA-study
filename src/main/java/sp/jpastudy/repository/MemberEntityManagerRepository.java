package sp.jpastudy.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import sp.jpastudy.entity.Member;

import java.util.List;
import java.util.Optional;

//EntityManager 직접 사용 예제
//
//장점: JPA의 모든 기능에 접근 가능, 세밀한 제어
//단점: 코드가 복잡함, 직접 관리해야 할 것이 많음

@Repository
public class MemberEntityManagerRepository {

    @PersistenceContext
    private EntityManager entityManager;

    //    회원 저장
    @Transactional
    public Member save(Member member) {
        if (member.getId() == null) {
            entityManager.persist(member);
            return member;
        } else {
            return entityManager.merge(member);
        }
    }

    //    ID로 회원 조회
    public Optional<Member> findById(Long id) {
        Member member = entityManager.find(Member.class, id);
        return Optional.ofNullable(member);
    }

    //    이름으로 회원 조회
    public List<Member> findByName(String name) {
        String jpql = "SELECT m FROM Member m WHERE m.name = :name";

        TypedQuery<Member> query = entityManager.createQuery(jpql, Member.class);
        query.setParameter("name", name);

        return query.getResultList();
    }
}