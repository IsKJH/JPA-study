package sp.jpastudy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sp.jpastudy.entity.Member;

import java.util.List;

// @Query JPQL 사용 예제
//
// 장점: 객체지향 쿼리, 데이터베이스 독립적
// 단점: 런타임 오류 가능, 동적 쿼리 어려움

public interface MemberQueryJPQLRepository extends JpaRepository<Member, Long> {

    // 이름으로 회원 검색
    @Query("SELECT m FROM Member m WHERE m.name = :name")
    List<Member> findByName(@Param("name") String name);

    // 키워드로 이름 또는 이메일 검색
    @Query("SELECT m FROM Member m WHERE m.name LIKE %:keyword% OR m.email LIKE %:keyword%")
    List<Member> searchByKeyword(@Param("keyword") String keyword);
}
