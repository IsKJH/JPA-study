## JPA란 무엇인가?

JPA(Java Persistence API)는 자바 플랫폼에서 관계형 데이터베이스와 객체지향 프로그래밍 언어 간의 패러다임 불일치를 해결하기 위한 ORM(Object-Relational Mapping) 표준 스펙입니다.

### 기본 개념
- ORM: 객체와 관계형 데이터베이스의 데이터를 자동으로 매핑해주는 기술
- 표준 스펙: Jakarta EE의 일부로, 구현체가 아닌 인터페이스 명세
- 패러다임 불일치 해결: 객체지향과 관계형 데이터베이스 간의 차이를 추상화

---

## JPA 핵심 개념

### 1. Entity (엔티티)
```java
@Entity
@Table(name = "members")
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;
}
```
- 데이터베이스 테이블과 매핑되는 자바 객체
- `@Entity` 어노테이션으로 JPA가 관리하는 객체임을 선언

### 2. EntityManager (엔티티 매니저)
- JPA의 핵심 인터페이스
- 엔티티의 생명주기 관리 (저장, 조회, 수정, 삭제)
- 영속성 컨텍스트에 접근하는 관리자 역할

### 3. EntityManagerFactory
- EntityManager를 생성하는 팩토리
- 애플리케이션 전체에서 하나만 생성되어 공유
- 비용이 많이 들어 재사용 권장

### 4. Persistence Context (영속성 컨텍스트)
- **JPA의 가장 중요한 개념**
- 엔티티를 영구 저장하는 환경
- EntityManager를 통해 접근


### 5. 정리
- 순수 JPA에서는 개발자가 직접 위에 사항들을 처리해야하지만 Spring Boot를 사용하면 자동으로 EntityMangerFactory 생성, EntityManager 생성 및 주입, 트랙잭션 시작 / 커밋 / 롤백, EntityManger 닫기, 커넥션 풀 관리를 자동으로 해줘서 개발자는 Entity 클래스만 만들고 메서드만 호출하면 됨
---

## JPA 내부 구조

### 1. 영속성 컨텍스트 동작 원리

```
[Application] ← → [EntityManager] ← → [Persistence Context] ← → [Database]
                                        ↓
                                   [1차 캐시]
                                   [더티 체킹]
                                   [지연 로딩]
```

### 2. 엔티티 생명주기

```java
// 1. 비영속 (new/transient): JPA와 전혀 관계없는 새로운 상태
Member member = new Member();
member.setName("김철수");

// 2. 영속 (managed): 영속성 컨텍스트에 관리되는 상태
em.persist(member);

// 3. 준영속 (detached): 영속성 컨텍스트에서 분리된 상태
em.detach(member);

// 4. 삭제 (removed): 삭제된 상태
em.remove(member);
```

### 3. 1차 캐시 (First Level Cache)

```java
// 같은 ID로 두 번 조회해도 SQL은 한 번만 실행
Member member1 = em.find(Member.class, 1L); // SQL 실행
Member member2 = em.find(Member.class, 1L); // 1차 캐시에서 조회

System.out.println(member1 == member2); // true (동일한 인스턴스)
```

**특징:**
- 영속성 컨텍스트 내부에 존재
- Map<ID, Entity> 구조로 엔티티 저장
- 동일성(identity) 보장
- 성능 최적화 효과

### 4. 더티 체킹 (Dirty Checking)

```java
// 트랜잭션 시작
Member member = em.find(Member.class, 1L);
member.setName("변경된 이름"); // 단순 setter 호출

// 트랜잭션 커밋 시점에 자동으로 UPDATE SQL 실행
// em.update() 같은 메서드 호출 불필요
```

**동작 원리:**
1. 엔티티 조회 시 스냅샷 저장
2. 트랜잭션 커밋 시점에 스냅샷과 현재 상태 비교
3. 변경사항이 있으면 UPDATE SQL 자동 생성

### 5. 지연 로딩 (Lazy Loading)

```java
@Entity
public class Member {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team; // 프록시 객체로 초기화
}

Member member = em.find(Member.class, 1L);
System.out.println(member.getTeam().getName()); // 이 시점에 Team 조회 SQL 실행
```

**특징:**
- 연관된 엔티티를 실제 사용하는 시점에 로딩
- 프록시 객체 사용
- N+1 문제 주의 필요

---

## 영속성 컨텍스트 상세

### 1. 플러시 (Flush)
영속성 컨텍스트의 변경 내용을 데이터베이스에 반영하는 것

```java
// 플러시 발생 시점
em.flush(); // 직접 호출
transaction.commit(); // 트랜잭션 커밋
// JPQL 쿼리 실행 시 자동 플러시
```

**플러시 과정:**
1. 변경 감지(더티 체킹)
2. 수정된 엔티티를 쓰기 지연 SQL 저장소에 등록
3. 쓰기 지연 SQL 저장소의 쿼리를 데이터베이스에 전송

### 2. 쓰기 지연 (Transactional Write-behind)

```java
EntityManager em = emf.createEntityManager();
EntityTransaction transaction = em.getTransaction();
transaction.begin();

em.persist(memberA); // INSERT SQL을 생성해서 쓰기 지연 SQL 저장소에 저장
em.persist(memberB); // INSERT SQL을 생성해서 쓰기 지연 SQL 저장소에 저장

transaction.commit(); // 이 시점에 SQL을 DB에 전송 (플러시)
```

---

## JPA 장단점

### 장점
1. **생산성 향상**
    - CRUD SQL 자동 생성
    - 반복적인 코드 제거
    - 개발 시간 단축

2. **유지보수성**
    - 필드 추가/삭제 시 SQL 자동 변경
    - 객체지향적 코드로 가독성 향상

3. **패러다임 불일치 해결**
    - 상속, 연관관계, 객체 그래프 탐색 등

4. **성능 최적화**
    - 1차 캐시
    - 지연 로딩
    - 쓰기 지연

5. **데이터베이스 독립성**
    - Dialect를 통한 DB 종속성 해결

### 단점
1. **학습 곡선**
    - 복잡한 내부 구조 이해 필요
    - 영속성 컨텍스트 개념 숙지 필요

2. **성능 이슈**
    - N+1 문제
    - 복잡한 쿼리의 성능 저하
    - 대용량 데이터 처리 시 메모리 부족

3. **디버깅 어려움**
    - 자동 생성된 SQL 추적 어려움
    - 예상과 다른 SQL 실행

4. **세밀한 제어 한계**
    - 복잡한 통계 쿼리 작성 어려움
    - 특정 DB 기능 활용 제한

---

## Hibernate와 JPA 관계

### JPA vs Hibernate
```
JPA (Interface)
├── Hibernate (구현체)
├── EclipseLink (구현체)
└── OpenJPA (구현체)
```

### 특징
- **JPA**: 표준 스펙, 인터페이스
- **Hibernate**: JPA의 가장 인기 있는 구현체
- **Spring Data JPA**: Spring에서 JPA를 더 쉽게 사용할 수 있게 해주는 모듈

### 실제 사용
```java
// JPA 표준
EntityManager em; // javax.persistence.EntityManager

// Hibernate 고유 기능
Session session = em.unwrap(Session.class); // Hibernate Session 접근
```