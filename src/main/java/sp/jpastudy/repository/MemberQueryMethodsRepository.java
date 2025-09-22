package sp.jpastudy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sp.jpastudy.entity.Member;

import java.util.List;

// Query Methods 사용 예제
//
// 장점: 메서드 이름만으로 쿼리 의도 파악 가능, 간단한 CRUD
// 단점: 복잡한 쿼리 한계, 동적 쿼리 불가능

public interface MemberQueryMethodsRepository extends JpaRepository<Member, Long> {

    // 이름으로 회원 검색
    List<Member> findByName(String name);

    // 나이가 특정 값보다 큰 회원 검색
    List<Member> findByAgeGreaterThan(Integer age);
}
