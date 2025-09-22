package sp.jpastudy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sp.jpastudy.entity.Member;

import java.util.List;

// @Query Native SQL 사용 예제
//
// 장점: 최고 성능, 복잡한 쿼리 가능, 특정 DB 기능 활용
// 단점: DB 종속성, 타입 안정성 부족

public interface MemberQueryNativeSQLRepository extends JpaRepository<Member, Long> {

    // 이름으로 회원 검색
    @Query(value = "SELECT * FROM members WHERE name = :name", nativeQuery = true)
    List<Member> findByName(@Param("name") String name);

    // 도시별 평균 급여 조회
    @Query(value = "SELECT city, AVG(salary) as avg_salary FROM members GROUP BY city", nativeQuery = true)
    List<Object[]> getCityAverageSalary();
}
