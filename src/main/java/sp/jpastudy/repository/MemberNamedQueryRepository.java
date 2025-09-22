package sp.jpastudy.repository;

import com.fasterxml.jackson.databind.util.Named;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import sp.jpastudy.entity.Member;

import java.util.List;

//Named Query 사용 예제
//
//장점: 쿼리를 엔티티에 미리 정의해서 재사용 가능, 애플리케이션 시작 시 검증
//단점: 엔티티 클래스가 복잡해짐, 동적 쿼리 불가능

public interface MemberNamedQueryRepository extends JpaRepository<Member, Long> {

    //    이름으로 회원 검색 (Named Query 사용)
    List<Member> findByNameNamedQuery(@Param("name") String name);

    //    활성 회원 조회 (Named Query 사용)
    List<Member> findActiveMembers();
}