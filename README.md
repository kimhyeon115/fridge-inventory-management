# 🧊 냉장고 재고 관리 시스템 (Fridge Inventory Management)

가정 내 냉장고의 식재료 유통기한을 효율적으로 관리하고 소비 패턴을 추적하기 위한 Spring Boot 기반의 백엔드 프로젝트입니다.

---

## 🛠 Tech Stack

프로젝트의 안정성과 확장성을 고려하여 다음과 같은 기술 스택을 구성하였습니다.

* **Framework**: Spring Boot 3.4.3
* **Build Tool**: Gradle
* **Database**: MariaDB
* **ORM**: Spring Data JPA
* **Testing**: JUnit 5, AssertJ
* **Environment Management**: Dotenv (환경 변수 보안 관리)
* **Language**: Java 17

---

## 🚀 Key Features & Implementation Details

### 1. 데이터베이스 연동 및 관리
* **JPA & MariaDB**: 객체 지향적인 데이터 모델링을 위해 JPA를 도입하였으며, MariaDB와의 안정적인 연동을 확인하였습니다.
* **Schema**: 식재료(Ingredient), 카테고리(Category), 보관 장소(Storage) 등의 엔티티를 설계하여 효율적인 재고 추적 기능을 구현 중입니다.

### 2. 보안 및 환경 설정
* **Dotenv**: DB 접속 정보와 같은 민감한 데이터를 소스 코드와 분리하여 `.env` 파일로 관리하며, 보안 사고를 방지하기 위해 `.gitignore` 설정을 완료하였습니다.

### 3. 품질 보증 (Quality Assurance)
* **JUnit 5**: 비즈니스 로직의 신뢰성을 확보하기 위해 테스트 환경을 구축하였으며, AssertJ를 활용하여 가독성 높은 테스트 코드를 작성하고 있습니다.

---

## 📂 Project Structure

```text
src/
 ├── main/
 │    ├── java/com/hyeon/fridge/
 │    │    ├── domain/         # Entity
 │    │    └── repository/     # Repository
 │    │    └── service/        # 비즈니스 로직
 │    └── resources/
 │         ├── application.properties
 │         └── templates/
 └── test/                     # JUnit 테스트 코드
