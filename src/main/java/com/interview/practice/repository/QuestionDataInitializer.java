package com.interview.practice.repository;

import com.interview.practice.domain.Question;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class QuestionDataInitializer {

    private final QuestionRepository questionRepository;

    public QuestionDataInitializer(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    @PostConstruct
    public void init() {
        if (questionRepository.count() > 0) {
            return;
        }

        seedJavaQuestions();
        seedSpringQuestions();
        seedSpringBootQuestions();
        seedRedisCacheQuestions();
        seedDatabaseQuestions();
        seedJpaOrmQuestions();
        seedSystemDesignQuestions();
        seedJvmQuestions();
        seedTroubleshootingQuestions();
        seedEngineeringQuestions();
        seedSelfIntroductionQuestions();
        seedRequestedInterviewBasics();
        applyContentAdjustments();
    }

    private void seedSelfIntroductionQuestions() {
        Question q4 = saveRootQuestion(
                "자기소개",
                1,
                "장점 (+ 이유)",
                "일을 대하는 태도, 완결성, 안정성, 근본 원인, 실행력"
        );
        setBestAnswer(
                q4,
                """
                        “일을 대하는 태도”가 저의 가장 큰 장점입니다. ‘시작을 했으면 끝까지’라는 마음으로 시스템의 안정성을 책임지기 위해 노력합니다.
                        먼저, 시스템의 안정성을 높이기 위해 눈앞의 에러를 고치는 것이 아닌 근본적인 원인을 파악해 완결성있는 구조를 만드는 것을 지향합니다.
                        특히 물류는 장애가 물동량 지체로 이어질 수 있는 만큼, 발생할 수 있는 오류들에 대한 대안들을 수립하는 습관을 가지고 있습니다.
                        덕분에 압박감을 견딜 줄 알고 있으며, 우선 순위에 따라 침착하게 업무를 완수하여 목표한 결과물을 반드시 만들어내는 실행력을 보유하고 있습니다.
                        """
        );

        Question q5 = saveRootQuestion(
                "자기소개",
                1,
                "단점 (+ 보완 방법)",
                "속도, 협업 부담, 공유, 우선순위 조율"
        );
        setBestAnswer(
                q5,
                """
                        일이 주어지면 미루는 것을 싫어하고, 빠르게 처리하려다 보니 동료들에게 업무 부담을 줄 때가 있습니다. 그래서 협업 시에 진행 상황을 주기적으로 공유하고, 전체 프로젝트의 호흡에 맞춰 일의 우선 순위를 조율하고 있습니다.
                        """
        );

        Question q6 = saveRootQuestion(
                "자기소개",
                1,
                "자기소개 (30초~1분)",
                "완결성, 실행력, 리스크 관리, 소통, 물류 시스템"
        );
        setBestAnswer(
                q6,
                """
                        "안녕하세요, 체계 안에서 효율을 찾는 개발자, 강용훈입니다. 저는 8년 동안 백엔드 시스템을 구축하며, '내실 있는 시스템'을 만드는 데 집중해 왔습니다. 제가 CJ대한통운 TES 물류기술연구소에서 '진짜 일 잘하는 개발자'로 기여할 수 있는 이유는 두 가지입니다.
                        첫째, 근본을 해결하는 완결성입니다. 단순히 눈앞의 오류를 수정하는 것에 그치지 않고, 장애가 물동량 지체로 직결되는 물류 산업의 특성을 고려해 구조적인 완결성을 추구합니다. 항상 '플랜 B'를 수립하는 리스크 관리 습관으로 시스템 안정성을 극대화해 왔습니다.
                        둘째, 목표를 현실로 만드는 실행력입니다. 저는 시작한 일은 반드시 끝을 맺습니다. 업무 압박이 높은 상황에서도 침착하게 우선순위를 나누어 목표한 결과물을 만들어냅니다. 때로는 빠른 추진력이 동료들에게 부담이 되지 않도록, 상황을 투명하게 공유하고 조율하는 소통 능력까지 갖추었습니다.
                        이러한 저의 역량을 바탕으로, CJ대한통운의 거대한 물류 체계 안에서 기술적 빈틈을 메우고 운영 효율을 극대화하는 든든한 백엔드 전문가가 되겠습니다."
                        """
        );

        Question q7 = saveRootQuestion(
                "자기소개",
                1,
                "회사 지원 동기",
                "TES 연구소, 스마트 물류, 대규모 트래픽, 내실 있는 설계, 운영 효율"
        );
        setBestAnswer(
                q7,
                """
                        [회사만의 특징: 압도적 규모와 기술의 집약체]
                        "대한민국 물류의 동맥을 담당하는 CJ대한통운, 그중에서도 기술로 미래를 설계하는 TES 물류기술연구소는 백엔드 개발자로서 가장 도전적인 과제와 마주할 수 있는 곳이라 확신합니다. 수천만 건의 데이터를 실시간으로 처리하며 단 1분의 공백도 허용하지 않는 물류 시스템의 긴장감은, 제가 추구해온 **'내실 있는 시스템 설계'**를 가장 가치 있게 증명할 수 있는 무대입니다."
                        또한, 복잡한 물류 프로세스 속의 비효율을 찾아내고 이를 견고한 기술로 최적화하는 과정에서 저 또한 한 단계 더 깊이 있는 전문가로 거듭나고 싶습니다.
                        추진력 있는 실행력으로 연구소의 기술이 현장에 빠르게 안착하도록 돕겠습니다
                        "CJ대한통운은 단순 배송을 넘어 인공지능, 로봇, 데이터 기반의 **'스마트 물류'**를 선도하는 곳이기에, 개발자로서 가장 고도화된 시스템을 다룰 기회라 생각했습니다.”
                        """
        );

        Question q8 = saveRootQuestion(
                "자기소개",
                1,
                "직무 지원 동기",
                "OMS, WMS, WCS, DDD, 아키텍처, 리스크 차단, 무결성"
        );
        setBestAnswer(
                q8,
                """
                        TES물류기술연구소의 서버 개발 직무는 OMS부터 WMS, WCS에 이르기까지 물류의 전 과정을 관통하는 가장 고도화된 비즈니스 로직을 다루는 곳입니다. 수많은 실시간 트랜잭션과 자동화 설비가 맞물리는 이 환경은, 백엔드 개발자로서 도메인의 복잡성을 해결하고 시스템의 무결성을 증명할 수 있는 가장 매력적인 무대라고 생각합니다."
                        [나의 성장 목표: DDD 기반의 고도화된 물류 아키텍트] "저는 단순히 기능을 구현하는 개발자를 넘어, 도메인 모델링(DDD)을 통해 비즈니스 요구사항을 유연하고 확장성 있는 구조로 설계하는 아키텍트로 성장하는 것이 목표입니다. 파편화된 물류 프로세스를 전략적으로 분리하고 응집도 높은 시스템으로 구축함으로써, 변화하는 물류 시장에 기민하게 대응할 수 있는 '기술적 토대'를 만들고 싶습니다."
                        [내가 기여할 부분: 시행착오 없는 설계와 안정적 구현] "저는 8년간 물류 현장에서 쌓은 도메인 지식과 **'안성CDC 주요 로직 오류 0%'**라는 성과를 통해 검증된 설계 역량을 보유하고 있습니다. 입사 후, TES 연구소가 지향하는 스마트 물류 시스템 구축 시 철저한 도메인 분석과 시뮬레이션 기반의 검증을 통해 리스크를 사전에 차단하겠습니다. 비즈니스의 복잡함 속에서도 흔들리지 않는 견고한 백엔드 시스템을 구축하여 CJ대한통운의 기술 경쟁력을 완성하겠습니다."
                        """
        );

        Question q9 = saveRootQuestion(
                "자기소개",
                1,
                "이직 사유",
                "성장, 스마트 물류, AI/로봇, 아키텍처 변화, 난제 해결"
        );
        setBestAnswer(
                q9,
                """
                        저는 현 직장에서 L-LIS 플랫폼이라는 환경에서 주로 웰푸드 물류 시스템 구축이라는 핵심 프로젝트들을 완수하였고, 그 과정에서 동료, 고객사로부터 많은 인정을 받았습니다. 현재 역할에서 충분한 성과를 거두며 시스템의 안정화를 이끌어냈다고 자부합니다.
                        하지만 향후 몇 년간 예정된 김천, 천안, 평택 자동화 프로젝트들이 기존 시스템의 복제에 머물 것으로 예상됩니다. 저는 TES물류기술연구소처럼 AI, 로봇, 빅데이터가 결합된 ‘스마트 물류’의 최전선에서 더 복잡하고 다양한 문제를 해결하며 책임을 다하고 싶습니다.
                        Q: "기존 시스템의 복제라고 하셨는데, 김천/천안/평택 프로젝트에서도 분명 새로운 문제나 효율화 포인트가 있지 않을까요?"
                        A(추천 방향): "물론 지점별 특성에 따른 최적화는 있겠지만, 저는 아키텍처 단계에서의 근본적인 변화나 신기술(AI/로봇)과의 긴밀한 통합을 갈망하고 있습니다. TES 연구소는 단순 시스템 구축을 넘어 물류의 패러다임을 바꾸는 곳이기에 저의 에너지를 더 가치 있게 쓸 수 있다고 판단했습니다."
                        Q: "우리 연구소에 오시면 예상보다 훨씬 더 복잡하고 해결 안 되는 난제들이 많을 텐데, 괜찮으신가요?"
                        A(추천 방향): "그것이 제가 이곳에 지원한 이유입니다. 저는 '물 샐 틈 없는 설계'를 지향하는 만큼, 난이도 높은 문제일수록 제 리스크 매니지먼트 역량과 실행력이 더 빛을 발할 것이라 확신합니다."
                        """
        );

        Question q10 = saveRootQuestion(
                "자기소개",
                1,
                "가장 힘들었던 경험",
                "오픈 준비, 원복, 우선순위, 플랜B, 리스크 매니지먼트"
        );
        setBestAnswer(
                q10,
                """
                        [상황 설명: 9개월간의 강도 높은 오픈 준비의 반복]
                        제과/통합 법인 및 광명 자동화 센터 구축 프로젝트 당시, 약 9개월간 이어진 고강도 오픈 준비 과정이 가장 기억에 남습니다. 44개 센터의 순차적 오픈과 더불어 자동화 센터 오픈을 동시에 진행해야 했었습니다. 특히 광명 센터의 경우 오픈 40일 정도 전부터 참여하기 시작하였지만, 최초 오픈 후 원복을 감행하였습니다. 이후 1/1일에는 SAP 오픈과 함께 광명을 제외한 전체 센터 오픈을 진행하였고, 5개월 간 매월 오픈 준비를 했지만 성수기 일정으로 오픈 준비만 반복되는 환경이었습니다.
                        (파트너사에 광명 물류 센터를 턴키로 맡겼었음)
                        [극복 방법: 침착함과 우선순위 조율]
                        "매월 주말과 밤낮을 가리지 않는 일정 속에서 저를 지탱한 것은 '내가 설계한 시스템은 내가 끝까지 책임진다'는 완결성이었습니다. 체력적으로 힘들었지만, 계속 우선 순위를 조정하며 일정을 조율했습니다. 특히 원복 상황에서는 실패의 원인을 철저히 분석하여 다음 오픈을 위한 '플랜 B'를 수립하는 데 집중했습니다."
                        [배운 점 및 적용: TES 연구소에서의 기여]
                        "이 경험을 통해 대규모 시스템 오픈 시 발생할 수 있는 변수들을 제어하는 **'리스크 매니지먼트'**의 중요성을 뼈저리게 배웠습니다. 이러한 끈기와 위기 대응 능력은 예측 불허의 변수가 많은 TES 물류기술연구소의 현장 기술 적용 과정에서, 어떤 상황에서도 흔들리지 않고 목표를 완수해내는 밑거름이 될 것입니다."
                        Q: "광명 센터 오픈 후 원복했을 때, 기술적인 원인은 무엇이었고 본인은 어떤 역할을 했나요?"
                        광명 물류 센터 개발에 참여하기 시작한 후 가장 먼저 진행한 작업이 대량 데이터 처리 테스트를 위한 WCS 실적 생성 배치를 만드는 것이었습니다. 그래서 이미 오픈 전 기술적 원인으로 대량 데이터 처리 시 발생하는 I/F 처리 속도 저하와 그에 따른 DB Lock 문제였습니다.
                        구조적인 재설계 없이는 정상 가동은 불가능하다는 판단으로 오픈을 할 수 없다고 계속 설득했었습니다. 하지만 여러 이유로 인해 오픈은 강행되었고, 결국 원복을 진행하게 되었었습니다.
                        이 경험을 통해 더 철저한 부하 테스트와 리스크 검증이 필요하다고 생각하였습니다.
                        """
        );

        Question q11 = saveRootQuestion(
                "자기소개",
                1,
                "가장 기억에 남는 성공 경험",
                "PL, TA, 오류 0%, WCS 시뮬레이터, 사전 검증, 정합성"
        );
        setBestAnswer(
                q11,
                """
                        "최근 1년간 진행한 웰푸드 안성CDC 자동화 물류센터 구축 프로젝트에서 PL 및 TA를 맡아, 시스템 오픈 후 **'WMS 주요 로직 오류 0%'**라는 무결성 성과를 달성한 경험이 가장 기억에 남습니다. 6명의 개발 동료 분들을 리딩하며 초기 아키텍처 설계부터 WCS(물류 제어 시스템)와의 복잡한 인터페이스 설계를 총괄했습니다."
                        "단순한 기능 구현을 넘어 시스템의 안정성을 확보하기 위해 두 가지에 집중했습니다.
                        첫째, 'WCS 시뮬레이터'를 직접 설계하고 구현했습니다. 설비 측의 동작 방식을 면밀히 분석하여 실제 오픈 전 발생할 수 있는 수만 가지 예외 상황을 가상 환경에서 사전 검증했습니다.
                        둘째, 과거의 대규모 프로젝트 경험을 교훈 삼아 DB Lock 및 데이터 정합성 이슈를 원천 차단하는 구조적 설계를 도입했습니다. 장애 없는 시스템을 향한 집요함으로 모든 인터페이스 로직을 파고들어 검증한 결과, 오픈 초기 발생할 수 있는 리스크를 사전에 100% 제거할 수 있었습니다."
                        "그 결과, 대규모 자동화 설비가 가동되는 복잡한 환경에서도 단 한 건의 로직 오류 없는 성공적인 오픈을 이끌어냈습니다. 이 경험을 통해 '철저한 사전 검증이 최고의 리스크 관리'임을 다시 한번 깨닫게 되었습니다.
                        """
        );

        Question q12 = saveRootQuestion(
                "자기소개",
                1,
                "입사 후 가장 먼저 해야 할 일은 무엇인가?",
                "온보딩, 도메인 이해, 코드베이스 파악, 작은 기여, 방향성 정렬"
        );
        setBestAnswer(
                q12,
                """
                        1주차 : 팀의 도메인을 이해하려 노력하고, 코드베이스, 배포 프로세스를 파악합니다.
                        	질문 리스트를 만들고, 모르는 건 빠르게 물어봅니다.
                        2주차 : 작은 기여 - 문서 개선이나 작은 버그 수정부터 시작합니다.
                        	코드 리뷰를 적극적으로 요청합니다.
                        3,4주차 : 방향 확인 - 팀의 목표와 본인의 역할에 대해 이 방향이 맞는지
                        	팀장님과 확인 후 방향성을 정합니다.
                        """
        );

        Question q13 = saveRootQuestion(
                "자기소개",
                1,
                "5년 후 본인의 모습을 어떻게 그리고 있나요?",
                "시니어 아키텍트, 기술과 비즈니스 가교, 표준 아키텍처, 물류 시스템"
        );
        setBestAnswer(
                q13,
                """
                        [핵심 목표: 기술과 비즈니스의 가교]
                        "5년 후 저는 CJ대한통운 TES 연구소에서 **대한민국 물류 시스템의 표준 아키텍처를 설계하는 '시니어 아키텍트'**로 성장해 있을 것입니다. 단순히 코드를 잘 짜는 개발자를 넘어, 복잡한 물류 현장의 변수를 가장 효율적인 시스템 구조로 치환해내는 '기술과 비즈니스의 가교' 역할을 수행하고자 합니다."
                        """
        );

        saveRootQuestion(
                "자기소개",
                1,
                "WCS 시뮬레이터를 자체 구현하셨는데, 실제 설비와 시뮬레이터 간의 '데이터 정합성' 차이를 어떻게 극복하셨나요?",
                "물리적 지연시간, 타임아웃, 네트워크 유실, 정합성"
        );
        saveRootQuestion(
                "자기소개",
                1,
                "'주요 로직 오류 0%'는 놀라운 성과입니다. 이를 유지하기 위해 코드 리뷰나 테스트 자동화 측면에서 PL로서 어떤 가이드라인을 세우셨나요?",
                "코드 리뷰, 테스트 자동화, PL 가이드라인, 무결성"
        );
        saveRootQuestion(
                "자기소개",
                1,
                "시뮬레이터 구현 시 본인이 평소 사용해보고 싶었던 프레임워크를 적용했다고 하셨는데, 구체적으로 어떤 기술 스택이었고 왜 그 기술이 해당 문제 해결에 적합했나요?",
                "기술 스택, 프레임워크 선택 이유, 문제 적합성"
        );
        saveRootQuestion(
                "자기소개",
                1,
                "설비 측 결함으로 오픈이 지연될 때, WMS 로직을 어떻게 고도화하여 '재고 뒤틀림'을 방지하셨나요? 구체적인 예외 처리 사례를 들어주세요.",
                "예외 처리, 재고 정합성, 지연 대응, 고도화"
        );
        saveRootQuestion(
                "자기소개",
                1,
                "광명 프로젝트 당시, PDA 개발에서 WMS 전체 리딩으로 R&R이 확장되었습니다. 갑작스러운 역할 변화에서 우선순위를 어떻게 재설정하여 위기를 극복하셨나요?",
                "R&R 확장, 우선순위 재설정, 위기 극복"
        );
        saveRootQuestion(
                "자기소개",
                1,
                "기존 광명의 WCS 로직을 '역으로 분석'하셨다고 했는데, 문서화되지 않은 로직을 분석할 때 본인만의 노하우가 있다면 무엇인가요?",
                "역분석, 문서화되지 않은 로직, 분석 노하우"
        );
        saveRootQuestion(
                "자기소개",
                1,
                "티웨이항공 시절, Batch 성능을 66% 개선(60분->20분)하셨습니다. 쿼리 최적화 외에 아키텍처나 인덱스 설계 측면에서 어떤 근본적인 변화를 주셨나요?",
                "배치 성능 개선, 아키텍처, 인덱스 설계, 근본 변화"
        );
        saveRootQuestion(
                "자기소개",
                1,
                "6명의 동료 개발자와 협업하며 PL로서 기술적 견해 차이가 발생했을 때, 이를 조율하고 하나의 방향(무결성 설계)으로 이끈 구체적인 사례가 있나요?",
                "협업, 기술적 견해 차이, 조율, 무결성 설계"
        );

        Question q14 = saveRootQuestion(
                "자기소개",
                1,
                "결제/청구 시스템 고도화 및 간편결제 개발에서 배치 성능을 60분에서 20분으로 66% 개선하셨는데, 단순 쿼리 튜닝이었나요? 아니면 데이터 처리 방식(Paging, Chunk size 조절)이나 DB 파티셔닝 같은 구조적 변화도 있었나요?",
                "배치 성능 개선, 쿼리 튜닝, 페이징, 청크, 파티셔닝"
        );
        setBestAnswer(q14, "답변을 작성해주세요");

        Question q15 = saveRootQuestion(
                "자기소개",
                1,
                "여러 간편결제(네이버, 라인 등) I/F를 설계할 때, 서로 다른 결제사 프로토콜을 공통화하기 위해 어떤 디자인 패턴(예: Strategy Pattern)을 적용하셨고 결제 실패 시 보상 트랜잭션은 어떻게 처리하셨나요?",
                "간편결제, 인터페이스, 전략 패턴, 프로토콜 공통화, 보상 트랜잭션"
        );
        setBestAnswer(q15, "답변을 작성해주세요");

        Question q16 = saveRootQuestion(
                "자기소개",
                1,
                "국내선 탑승 관리 시스템에서 기존 Socket 통신을 MQ 방식으로 전환한 결정적 계기는 무엇이었나요? (메시지 유실 방지, 비동기 처리, 확장성 중 핵심 가치)",
                "소켓, MQ, 메시지 유실 방지, 비동기 처리, 확장성"
        );
        setBestAnswer(q16, "답변을 작성해주세요");

        Question q17 = saveRootQuestion(
                "자기소개",
                1,
                "김포공항공사와 실시간 인터페이스 개발 시, 외부 기관 통신 장애가 발생했을 때 연쇄 장애(Cascading Failure)를 막기 위해 서킷 브레이커나 재시도 전략을 어떻게 적용하셨나요?",
                "실시간 인터페이스, 통신 장애, 연쇄 장애, 서킷 브레이커, 재시도"
        );
        setBestAnswer(q17, "답변을 작성해주세요");

        Question q18 = saveRootQuestion(
                "자기소개",
                1,
                "온라인 기내면세 프로젝트에서 운항 정보 연동 기반 실시간 재고 관리를 구현할 때, 이착륙에 따른 동기화 지연 문제를 캐싱 전략이나 동시성 제어로 어떻게 해결하셨나요?",
                "기내면세, 실시간 재고, 동기화 지연, 캐싱, 동시성 제어"
        );
        setBestAnswer(q18, "답변을 작성해주세요");

        Question q19 = saveRootQuestion(
                "자기소개",
                1,
                "면세점 아키텍처 설계 시 가장 중요하게 본 도메인 모델은 무엇이었고, 회계 처리 프로그램 개발에서 데이터 정합성을 어떤 방식으로 검증하셨나요?",
                "면세점 아키텍처, 도메인 모델, 회계 처리, 데이터 정합성 검증"
        );
        setBestAnswer(q19, "답변을 작성해주세요");

        Question q20 = saveRootQuestion(
                "자기소개",
                1,
                "TwayAirService 임직원 우대항공권 웹앱에서 자회사별로 다른 우대 정책을 코드 레벨에서 어떻게 유연하게 관리하셨나요? (정책 엔진 분리, 룰 엔진 도입 여부 포함)",
                "우대 정책, 정책 엔진, 룰 엔진, 유연한 설계"
        );
        setBestAnswer(q20, "답변을 작성해주세요");

        Question q21 = saveRootQuestion(
                "자기소개",
                1,
                "신규 결제 방식 추가 시, 기존 항공권 예약 로직과의 결합도를 낮추기 위해 어떤 설계적 노력을 하셨나요?",
                "신규 결제 방식, 결합도, 예약 로직 분리, 설계"
        );
        setBestAnswer(q21, "답변을 작성해주세요");

        Question q22 = saveRootQuestion(
                "자기소개",
                1,
                "안성CDC 자동화 물류 시스템 구축에서 WCS Simulator를 구현할 때, 실제 설비(PLC 등)의 물리적 지연과 네트워크 지연을 시뮬레이터에 어떻게 수치화해 반영하셨나요?",
                "안성CDC, WCS Simulator, PLC, 물리적 지연, 네트워크 지연, 수치화"
        );
        setBestAnswer(q22, "답변을 작성해주세요");

        Question q23 = saveRootQuestion(
                "자기소개",
                1,
                "안성CDC 프로젝트에서 '주요 로직 오류 0%'를 달성하기 위해, 개발 리더로서 팀원들에게 강조한 코드 리뷰 원칙과 단위 테스트 범위는 어느 정도였나요?",
                "코드 리뷰 원칙, 단위 테스트 범위, 주요 로직 오류 0%, 개발 리더"
        );
        setBestAnswer(q23, "답변을 작성해주세요");

        Question q24 = saveRootQuestion(
                "자기소개",
                1,
                "안성CDC 프로젝트에서 WMS와 WCS 간 인터페이스 설계 시, 메시지 중복 수신이나 처리 순서 역전 문제를 방지하기 위해 어떤 멱등성 보장 메커니즘을 사용하셨나요?",
                "WMS, WCS, 인터페이스, 메시지 중복, 순서 역전, 멱등성"
        );
        setBestAnswer(q24, "답변을 작성해주세요");

        Question q25 = saveRootQuestion(
                "자기소개",
                1,
                "웰푸드 역순출고통제연계 프로젝트에서 서로 다른 WMS 시스템 간 데이터 동기화를 구축할 때, 마스터 데이터의 기준(SSOT)은 어디에 두고 데이터 충돌 시 우선순위는 어떻게 결정하셨나요?",
                "웰푸드, 역순출고통제연계, WMS 동기화, SSOT, 데이터 충돌, 우선순위"
        );
        setBestAnswer(q25, "답변을 작성해주세요");

        Question q26 = saveRootQuestion(
                "자기소개",
                1,
                "웰푸드 역순출고통제연계 프로젝트에서 역순출고 도메인의 복잡한 취소/반품 로직을 처리하기 위한 상태 머신(State Machine) 설계 시 가장 고민했던 부분은 무엇이었나요?",
                "역순출고, 취소, 반품, 상태 머신, 도메인 설계"
        );
        setBestAnswer(q26, "답변을 작성해주세요");

        Question q27 = saveRootQuestion(
                "자기소개",
                1,
                "웰푸드 역순출고통제연계 프로젝트에서 여러 센터의 I/F를 통합 관리하면서 성능 병목이 있었다면, 어떤 방식으로 모니터링하고 해결하셨나요?",
                "I/F 통합, 성능 병목, 모니터링, 성능 해결"
        );
        setBestAnswer(q27, "답변을 작성해주세요");

        Question q28 = saveRootQuestion(
                "자기소개",
                1,
                "제과/푸드 통합 법인 및 광명 자동화 구축에서 기존 광명의 WCS 로직을 역분석할 때 가장 큰 장애물은 무엇이었고, 분석 결과를 WMS 설계에 어떻게 반영해 오픈 위기를 극복하셨나요?",
                "광명 자동화, WCS 역분석, 장애물, WMS 설계 반영, 오픈 위기"
        );
        setBestAnswer(q28, "답변을 작성해주세요");

        Question q29 = saveRootQuestion(
                "자기소개",
                1,
                "제과/푸드 통합 법인 및 광명 자동화 구축에서 PDA 전체 설계 시, 현장 작업자 편의성과 네트워크 음영 지역 데이터 유실 방지를 위해 어떤 오프라인 처리 전략을 사용하셨나요?",
                "PDA 설계, 작업자 편의성, 네트워크 음영, 데이터 유실 방지, 오프라인 처리"
        );
        setBestAnswer(q29, "답변을 작성해주세요");

        Question q30 = saveRootQuestion(
                "자기소개",
                1,
                "제과/푸드 통합 법인 및 광명 자동화 구축에서 본인 R&R을 넘어 프로젝트를 주도할 때, 팀 내 갈등이나 리소스 부족 문제를 어떤 리더십으로 해결하셨나요?",
                "R&R 확장, 프로젝트 주도, 팀 갈등, 리소스 부족, 리더십"
        );
        setBestAnswer(q30, "답변을 작성해주세요");

        Question q31 = saveRootQuestion(
                "자기소개",
                1,
                "영남/칠성 자동화 시스템 구축에서 PDA 개발 시 실제 작업자의 동선을 줄이기 위해 알고리즘적으로 반영한 부분이 있었나요?",
                "영남, 칠성, 자동화, PDA, 작업 동선 최적화, 알고리즘"
        );
        setBestAnswer(q31, "답변을 작성해주세요");

        Question q32 = saveRootQuestion(
                "자기소개",
                1,
                "영남/칠성 자동화 시스템 구축에서 자동화 설비 연동으로 발생하는 대량 트랜잭션의 DB 부담을 줄이기 위해 어떤 쿼리 최적화나 인덱스 전략을 사용하셨나요?",
                "자동화 설비 연동, 대량 트랜잭션, DB 부담, 쿼리 최적화, 인덱스"
        );
        setBestAnswer(q32, "답변을 작성해주세요");

        Question q33 = saveRootQuestion(
                "자기소개",
                1,
                "영남/칠성 자동화 시스템 구축에서 PE(Project Engineer)로서 현장 돌발 상황(설비 오작동 등)에 대응하며 WMS 로직을 수정한 경험이 있다면 무엇인가요?",
                "PE, 현장 돌발 상황, 설비 오작동, WMS 로직 수정"
        );
        setBestAnswer(q33, "답변을 작성해주세요");

        Question q34 = saveRootQuestion(
                "자기소개",
                1,
                "설비제어플랫폼 모니터링 서비스 개발에서 WMS, WCS, SAP 인터페이스 모니터링 시 데이터 흐름(Tracing)을 한눈에 파악하기 위해 대시보드를 어떤 지표 중심으로 구성하셨나요?",
                "설비제어플랫폼, 모니터링, Tracing, 대시보드 지표, WMS WCS SAP"
        );
        setBestAnswer(q34, "답변을 작성해주세요");

        Question q35 = saveRootQuestion(
                "자기소개",
                1,
                "설비제어플랫폼 모니터링 서비스 개발에서 실시간 모니터링 데이터 수집 시 시스템 성능 부하를 줄이기 위해 Pull/Push 중 어떤 방식을 선택했고 그 이유는 무엇이었나요?",
                "실시간 모니터링, 데이터 수집, 시스템 부하, Pull, Push"
        );
        setBestAnswer(q35, "답변을 작성해주세요");

        Question q36 = saveRootQuestion(
                "자기소개",
                1,
                "설비제어플랫폼 모니터링 서비스 개발에서 SAP 인터페이스 설계 시 ERP 데이터 규격 차이를 해결하기 위해 어떤 어댑터 구조를 활용하셨나요?",
                "SAP 인터페이스, ERP 데이터 규격, 어댑터 구조, 인터페이스 설계"
        );
        setBestAnswer(q36, "답변을 작성해주세요");
    }

    private void seedJavaQuestions() {
        Question q1 = saveRootQuestion(
                "Java",
                1,
                "Java에서 equals와 hashCode를 함께 재정의해야 하는 이유를 설명해 주세요.",
                "equals/hashCode 계약, HashMap, Set, 불변성, 충돌"
        );
        Question q1f1 = saveFollowUpQuestion(
                q1,
                2,
                "equals/hashCode를 재정의한 객체를 HashMap의 key로 사용할 때 주의할 점은 무엇인가요?",
                "mutable field, key 불변성, 조회 실패, 버그 재현"
        );
        saveFollowUpQuestion(
                q1f1,
                3,
                "실무에서 key 필드 변경으로 조회가 안 되는 장애가 발생했다면, 어떤 방식으로 원인 확인과 재발 방지를 하시겠습니까?",
                "재현 테스트, 로그 추적, immutable 객체, 코드 리뷰 규칙, 정적 분석"
        );

        Question q2 = saveRootQuestion(
                "Java",
                1,
                "Java의 checked exception과 unchecked exception을 어떻게 구분해서 설계하시나요?",
                "복구 가능성, API 계약, RuntimeException, 계층별 처리, 일관성"
        );
        Question q2f1 = saveFollowUpQuestion(
                q2,
                2,
                "Spring 서비스 계층에서 예외를 잡아 변환할 때, 어떤 예외는 그대로 전파하고 어떤 예외는 변환해야 하나요?",
                "비즈니스 예외, 인프라 예외, wrapping, 예외 번역, 트랜잭션 롤백"
        );
        saveFollowUpQuestion(
                q2f1,
                3,
                "예외 변환이 과도해 디버깅이 어려워졌다면 어떤 원칙으로 단순화하시겠습니까?",
                "원인 보존(cause), 공통 에러 코드, 계층 경계, 로깅 표준"
        );
    }

    private void seedSpringQuestions() {
        Question q1 = saveRootQuestion(
                "Spring",
                1,
                "Spring AOP 기반 @Transactional이 동작하는 내부 원리를 설명해 주세요.",
                "프록시, AOP, 메서드 경계, 트랜잭션 매니저, self-invocation"
        );
        Question q1f1 = saveFollowUpQuestion(
                q1,
                2,
                "@Transactional 메서드를 같은 클래스 내부에서 호출했을 때 트랜잭션이 기대대로 동작하지 않는 이유는 무엇인가요?",
                "self invocation, proxy bypass, 분리된 빈, 설계 개선"
        );
        saveFollowUpQuestion(
                q1f1,
                3,
                "REQUIRES_NEW 전파를 남용했을 때 어떤 문제가 생길 수 있고, 어떤 기준으로 사용을 제한하시겠습니까?",
                "커넥션 점유, 락 지속 시간, 데이터 정합성, 감사 로그, 최소 사용"
        );

        Question q2 = saveRootQuestion(
                "Spring",
                1,
                "Bean Scope(singleton, prototype, request)를 선택하는 기준과 주의사항을 설명해 주세요.",
                "스코프, 상태 보관, thread safety, 메모리, 라이프사이클"
        );
        Question q2f1 = saveFollowUpQuestion(
                q2,
                2,
                "singleton bean에서 상태를 잘못 보관해 동시성 이슈가 발생했다면 어떤 방식으로 수정하시겠습니까?",
                "stateless, 불변 객체, synchronized 회피, ThreadLocal 주의"
        );
        saveFollowUpQuestion(
                q2f1,
                3,
                "request scope 객체를 singleton에서 안전하게 사용하려면 어떤 방법을 쓰시나요?",
                "ObjectProvider, proxyMode, scoped proxy, 책임 분리"
        );

        Question q3 = saveRootQuestion(
                "Spring",
                1,
                "Spring IoC와 DI의 개념을 설명하고, 두 개념이 설계 품질에 주는 영향을 말씀해 주세요.",
                "IoC 컨테이너, DI, 결합도, 테스트 용이성, 객체 생명주기"
        );
        Question q3f1 = saveFollowUpQuestion(
                q3,
                2,
                "생성자 주입과 필드 주입을 비교하고, 실무에서 생성자 주입을 선호하는 이유를 설명해 주세요.",
                "생성자 주입, 불변성, 순환 참조 감지, 테스트, 명시적 의존성"
        );
        saveFollowUpQuestion(
                q3f1,
                3,
                "DI가 과도해져 객체 그래프가 복잡해졌을 때 어떤 기준으로 모듈 경계를 재설계하시겠습니까?",
                "모듈 응집도, 인터페이스 분리, 책임 재배치, 패키지 구조, 의존성 역전"
        );

        Question q4 = saveRootQuestion(
                "Spring",
                1,
                "트랜잭션의 ACID 속성을 설명하고, 각각이 Spring/JPA 실무에서 어떻게 보장되는지 말씀해 주세요.",
                "Atomicity, Consistency, Isolation, Durability, 트랜잭션 매니저"
        );
        Question q4f1 = saveFollowUpQuestion(
                q4,
                2,
                "격리 수준(Isolation) 선택에 따라 발생할 수 있는 이상 현상과 서비스 영향도를 설명해 주세요.",
                "dirty read, non-repeatable read, phantom read, 격리 수준, 성능 트레이드오프"
        );
        saveFollowUpQuestion(
                q4f1,
                3,
                "정합성과 처리량 요구가 충돌할 때 ACID 보장을 어디까지 유지하고 어떤 보완 전략을 사용하시나요?",
                "트랜잭션 경계 축소, 보상 처리, eventual consistency, 재시도, 멱등성"
        );
    }

    private void seedSpringBootQuestions() {
        Question q1 = saveRootQuestion(
                "Spring Boot",
                1,
                "Spring Boot Auto Configuration이 적용되는 흐름과 조건부 빈 등록(@Conditional)의 핵심을 설명해 주세요.",
                "AutoConfiguration, spring.factories, 조건부 로딩, 클래스패스, 우선순위"
        );
        Question q1f1 = saveFollowUpQuestion(
                q1,
                2,
                "원하지 않는 Auto Configuration이 활성화되어 장애가 났다면 어떤 순서로 진단하고 차단하시겠습니까?",
                "ConditionEvaluationReport, exclude, 프로파일 분리, 설정 검증"
        );
        saveFollowUpQuestion(
                q1f1,
                3,
                "운영 환경별 설정(dev/stage/prod) 드리프트를 줄이기 위한 구성 관리 전략을 설명해 주세요.",
                "profile, config server, 환경 변수, secrets 관리, 배포 파이프라인"
        );

        Question q2 = saveRootQuestion(
                "Spring Boot",
                1,
                "Actuator의 health/readiness/liveness를 어떻게 구성하고 운영 기준으로 활용하시나요?",
                "actuator, health indicator, readiness, liveness, 장애 격리"
        );
        Question q2f1 = saveFollowUpQuestion(
                q2,
                2,
                "readiness probe가 실패할 때 트래픽을 차단해야 하는 상황과, 단순 경고로 끝내야 하는 상황을 구분해 주세요.",
                "의존성 장애, grace period, 서킷 브레이커, 부분 장애 대응"
        );
        saveFollowUpQuestion(
                q2f1,
                3,
                "헬스체크가 외부 시스템 호출로 인해 오히려 장애를 유발할 때 개선 방법은 무엇인가요?",
                "timeout, 캐시된 상태, 비동기 체크, 최소 의존성"
        );
    }

    private void seedRedisCacheQuestions() {
        Question q1 = saveRootQuestion(
                "Redis Cache",
                1,
                "Redis를 캐시로 사용할 때 Cache Aside 전략의 장단점과 적용 기준을 설명해 주세요.",
                "Cache Aside, hit ratio, stale data, TTL, 캐시 미스"
        );
        Question q1f1 = saveFollowUpQuestion(
                q1,
                2,
                "캐시 스탬피드(동시 만료) 상황을 막기 위한 실무적인 기법은 무엇이 있나요?",
                "jitter TTL, mutex lock, request coalescing, 선계산(warm-up)"
        );
        saveFollowUpQuestion(
                q1f1,
                3,
                "Redis 장애로 캐시가 전부 비워졌을 때 DB 과부하를 막는 비상 대응 플랜을 설명해 주세요.",
                "rate limit, degraded mode, fallback, bulkhead, 단계적 복구"
        );

        Question q2 = saveRootQuestion(
                "Redis Cache",
                1,
                "분산 락을 Redis로 구현할 때 주의해야 할 포인트를 설명해 주세요.",
                "SET NX PX, 만료 시간, lock ownership, Lua Script, 안전 해제"
        );
        Question q2f1 = saveFollowUpQuestion(
                q2,
                2,
                "Redisson과 직접 Lua 기반 구현 사이에서 어떤 기준으로 선택하시나요?",
                "운영 복잡도, 신뢰성, 유지보수, 기능 요구사항, 관측성"
        );
        saveFollowUpQuestion(
                q2f1,
                3,
                "락 기반 설계가 병목이 되었을 때 대안 아키텍처를 제시해 주세요.",
                "idempotency key, 큐잉, 샤딩, optimistic locking, 재설계"
        );
    }

    private void seedDatabaseQuestions() {
        Question q2 = saveRootQuestion(
                "Database",
                1,
                "인덱스 설계 시 Cardinality와 Selectivity를 어떻게 해석하고 복합 인덱스 순서를 결정하시나요?",
                "cardinality, selectivity, 복합 인덱스, left-most prefix, 실행 계획"
        );
        Question q2f1 = saveFollowUpQuestion(
                q2,
                2,
                "슬로우 쿼리가 인덱스를 타지 않을 때 어떤 단계로 튜닝하시나요?",
                "EXPLAIN, 통계 정보, 쿼리 리라이트, covering index, limit 최적화"
        );
        saveFollowUpQuestion(
                q2f1,
                3,
                "인덱스 추가 후 쓰기 성능이 악화되었다면 어떤 기준으로 인덱스를 정리하시겠습니까?",
                "쓰기 증폭, 사용률 분석, 중복 인덱스 제거, 트래픽 패턴"
        );

        Question q3 = saveRootQuestion(
                "Database",
                1,
                "데이터베이스 인덱스(Index)란 무엇이며, 왜 사용하는지 설명하고 어떤 컬럼에 인덱스를 걸어야 하는지 기준을 말해 주세요.",
                "B-Tree, 탐색 비용 감소, where/join/order by, 선택도, 업데이트 비용"
        );
        Question q3f1 = saveFollowUpQuestion(
                q3,
                2,
                "단일 인덱스와 복합 인덱스를 선택하는 기준, 그리고 복합 인덱스 컬럼 순서를 결정하는 방법을 설명해 주세요.",
                "복합 인덱스, left-most prefix, cardinality, selectivity, 실행계획"
        );
        saveFollowUpQuestion(
                q3f1,
                3,
                "인덱스가 많은 테이블에서 쓰기 성능이 급격히 저하될 때 진단/정리 절차를 설명해 주세요.",
                "인덱스 사용률, 중복 인덱스, write amplification, online DDL, 점진 적용"
        );
    }

    private void seedJpaOrmQuestions() {
        Question q1 = saveRootQuestion(
                "JPA/ORM",
                1,
                "JPA의 영속성 컨텍스트 1차 캐시, 더티 체킹, 쓰기 지연이 성능과 정합성에 주는 영향을 설명해 주세요.",
                "Persistence Context, Dirty Checking, Write-behind, Flush, 트랜잭션"
        );
        Question q1f1 = saveFollowUpQuestion(
                q1,
                2,
                "flush 시점이 예상과 달라 발생하는 실무 이슈에는 어떤 것들이 있나요?",
                "flush mode, JPQL 실행 전 flush, 제약조건 예외, 배치 처리"
        );
        saveFollowUpQuestion(
                q1f1,
                3,
                "대량 업데이트를 JPA로 처리할 때 메모리 사용량과 성능을 개선하는 방법을 설명해 주세요.",
                "batch size, clear, flush 주기, bulk query, 영속성 컨텍스트 초기화"
        );

        Question q2 = saveRootQuestion(
                "JPA/ORM",
                1,
                "N+1 문제를 재현하고 해결하는 대표 방법을 설명해 주세요.",
                "fetch join, entity graph, batch fetch size, 지연 로딩, SQL 확인"
        );
        Question q2f1 = saveFollowUpQuestion(
                q2,
                2,
                "fetch join을 과도하게 사용했을 때 생길 수 있는 부작용은 무엇인가요?",
                "중복 row, 페이징 불가, 메모리 증가, 카테시안 곱"
        );
        saveFollowUpQuestion(
                q2f1,
                3,
                "도메인별 조회 패턴이 다른 상황에서 Repository/Query 모델을 어떻게 분리하시겠습니까?",
                "CQRS-lite, 전용 조회 쿼리, DTO projection, 책임 분리"
        );
    }

    private void seedSystemDesignQuestions() {
        Question q1 = saveRootQuestion(
                "System Design",
                1,
                "대규모 트래픽을 처리하는 분산 환경에서 Rate Limiter를 설계할 때 어떤 알고리즘과 저장소를 선택하시겠습니까?",
                "Token Bucket, Leaky Bucket, Sliding Window, Redis, Lua Script"
        );
        Question q1f1 = saveFollowUpQuestion(
                q1,
                2,
                "Redis 기반 Token Bucket 구현에서 동시성 이슈를 어떻게 해결하시나요?",
                "Lua Script, 원자성, race condition, 분산 환경"
        );
        saveFollowUpQuestion(
                q1f1,
                3,
                "멀티 리전에 배포된 환경에서 전역 제한과 지역 제한을 함께 만족시키는 전략을 설명해 주세요.",
                "로컬 제한, 글로벌 제한, eventual consistency, 사용자 경험"
        );

        Question q2 = saveRootQuestion(
                "System Design",
                1,
                "대규모 트래픽 발생 시 트래픽 분산과 서버 스케일 아웃을 어떤 순서와 기준으로 설계하시겠습니까?",
                "로드밸런서, 무상태 서버, 오토스케일링, 세션 분리, 병목 지점"
        );
        Question q2f1 = saveFollowUpQuestion(
                q2,
                2,
                "스케일 업과 스케일 아웃의 장단점을 비용, 장애 영향도, 운영 복잡도 관점에서 비교해 주세요.",
                "vertical scaling, horizontal scaling, SPOF, 비용 효율, 탄력성"
        );
        saveFollowUpQuestion(
                q2f1,
                3,
                "급격한 피크 트래픽에서 스케일 아웃만으로 해결되지 않을 때 어떤 보호 전략을 추가하시겠습니까?",
                "큐잉, 백프레셔, rate limit, graceful degradation, 우선순위 처리"
        );

        Question q3 = saveRootQuestion(
                "System Design",
                1,
                "모놀리식에서 MSA로 전환할 때 서비스 경계를 어떻게 나누고, 분산 트랜잭션은 어떻게 처리하시겠습니까?",
                "bounded context, 데이터 소유권, Saga Pattern, 보상 트랜잭션, 이벤트 기반"
        );
        Question q3f1 = saveFollowUpQuestion(
                q3,
                2,
                "Saga Pattern을 choreography와 orchestration 중 어떤 방식으로 선택하며, 실패 시나리오는 어떻게 설계하시나요?",
                "choreography, orchestration, 실패 복구, idempotency, 상태 추적"
        );
        saveFollowUpQuestion(
                q3f1,
                3,
                "분산 트랜잭션에서 중복 처리와 순서 보장 문제가 동시에 발생하면 어떤 일관성 전략을 적용하시겠습니까?",
                "exactly-once 한계, at-least-once, deduplication, outbox, 재시도 정책"
        );

        Question q4 = saveRootQuestion(
                "System Design",
                1,
                "Redis 캐시를 사용해 데이터베이스 부하를 줄일 때 어떤 데이터부터 캐시하고 어떻게 만료 정책을 설계하시겠습니까?",
                "hot key, TTL 정책, cache aside, invalidation, 관측 지표"
        );
        Question q4f1 = saveFollowUpQuestion(
                q4,
                2,
                "캐시 정합성과 성능 사이의 트레이드오프를 실무에서 어떤 기준으로 결정하시나요?",
                "stale 허용 범위, read/write 패턴, 동기/비동기 무효화, SLA"
        );
        saveFollowUpQuestion(
                q4f1,
                3,
                "핫키 쏠림으로 Redis 자체가 병목이 될 때 완화 전략을 제시해 주세요.",
                "key 분산, local cache, 요청 병합, 샤딩, 보호 캐시"
        );

        Question q5 = saveRootQuestion(
                "System Design",
                1,
                "대용량 트래픽을 처리할 때 로드밸런싱, 스케일링, 캐싱, 비동기 처리, DB 최적화를 어떤 우선순위로 적용하시겠습니까?",
                "로드 밸런싱, scale-up/scale-out, Redis 캐시, Kafka/RabbitMQ, read replica/sharding"
        );
        Question q5f1 = saveFollowUpQuestion(
                q5,
                2,
                "수직 확장과 수평 확장 중 현재 서비스 단계에서 어떤 전략이 더 유효한지 근거를 들어 설명해 주세요.",
                "비용 구조, 장애 전파, 확장 한계, 운영 난이도, 자동화"
        );
        saveFollowUpQuestion(
                q5f1,
                3,
                "읽기/쓰기 분리와 샤딩을 동시에 도입할 때 발생하는 정합성/운영 복잡도 이슈를 어떻게 관리하시나요?",
                "replication lag, 라우팅 키, 데이터 재분배, 모니터링, 운영 자동화"
        );
    }

    private void seedJvmQuestions() {
        Question q1 = saveRootQuestion(
                "JVM",
                1,
                "Java 애플리케이션에서 OOM이 발생했을 때, 8년차 엔지니어로서 원인 파악 절차를 설명해 주세요.",
                "Heap Dump, MAT, GC Log, 스레드 덤프, 메모리 누수"
        );
        Question q1f1 = saveFollowUpQuestion(
                q1,
                2,
                "ThreadLocal 사용으로 메모리 누수가 발생한 경우 Spring 환경에서 어떤 점을 점검하시나요?",
                "Thread Pool 재사용, remove(), interceptor/filter 정리, 컨텍스트 누수"
        );
        saveFollowUpQuestion(
                q1f1,
                3,
                "OOM 재발 방지를 위해 관측성과 릴리즈 프로세스를 어떻게 개선하시겠습니까?",
                "알림, 메모리 지표 대시보드, 카나리 배포, 회귀 테스트"
        );

        Question q2 = saveRootQuestion(
                "JVM",
                1,
                "멀티 프로세스와 멀티 스레드 모델을 Java 백엔드에서 어떤 기준으로 선택하시나요?",
                "격리 수준, 컨텍스트 스위칭, 메모리 사용량, 장애 전파, 운영 복잡도"
        );
        Question q2f1 = saveFollowUpQuestion(
                q2,
                2,
                "CPU 바운드와 I/O 바운드 작업이 섞인 환경에서 스레드 풀 전략을 어떻게 가져가시겠습니까?",
                "Thread Pool 분리, 큐 길이, backpressure, 코어 수, saturation"
        );
        saveFollowUpQuestion(
                q2f1,
                3,
                "멀티 스레드 환경에서 간헐적 레이스 컨디션이 발생할 때 재현과 원인 분석 절차를 설명해 주세요.",
                "happens-before, synchronized/lock, thread dump, stress test, observability"
        );
    }

    private void seedTroubleshootingQuestions() {
        Question q1 = saveRootQuestion(
                "Troubleshooting",
                1,
                "모놀리식에서 MSA로 전환하면서 겪었던 가장 큰 어려움을 하나 가정하고, 해결 방안을 설명해 주세요.",
                "서비스 경계, 데이터 정합성, 운영 복잡도, 점진 전환, 관측성"
        );
        Question q1f1 = saveFollowUpQuestion(
                q1,
                2,
                "전환 과정에서 장애를 최소화하기 위해 배포/롤백 전략을 어떻게 설계하시겠습니까?",
                "카나리 배포, 블루그린, feature flag, 롤백 자동화, 모니터링"
        );
        saveFollowUpQuestion(
                q1f1,
                3,
                "조직/팀 구조가 병목이 될 때 기술적 해결과 프로세스 개선을 어떻게 병행하시나요?",
                "팀 토폴로지, API 계약, ownership, 런북, SLO"
        );

        Question q2 = saveRootQuestion(
                "Troubleshooting",
                1,
                "Spring Boot, JPA, Kafka 같은 기술 스택을 선택할 때 어떤 기술적 근거와 검증 절차를 사용하시나요?",
                "요구사항 적합성, 학습 비용, 운영 성숙도, 대안 비교, PoC"
        );
        Question q2f1 = saveFollowUpQuestion(
                q2,
                2,
                "기술 선택 후 예상과 다른 성능/운영 이슈가 발생하면 어떤 기준으로 유지 vs 교체를 판단하시나요?",
                "총소유비용, 장애 빈도, 마이그레이션 리스크, 팀 역량, 장기 로드맵"
        );
        saveFollowUpQuestion(
                q2f1,
                3,
                "선택 근거를 팀에 설득하고 합의하기 위한 문서/실험 프레임워크를 설명해 주세요.",
                "ADR, 실험 지표, 의사결정 로그, 가설 검증, 회고"
        );

        Question q3 = saveRootQuestion(
                "Troubleshooting",
                1,
                "서비스 성능 병목 지점을 진단하고 프로파일링으로 해결했던 경험을 설명해 주세요.",
                "APM, flame graph, DB slow query, 병목 분리, 개선 검증"
        );
        Question q3f1 = saveFollowUpQuestion(
                q3,
                2,
                "CPU 병목과 I/O 병목을 구분할 때 어떤 지표와 도구를 우선적으로 보시나요?",
                "CPU usage, load average, wait time, thread state, latency percentile"
        );
        saveFollowUpQuestion(
                q3f1,
                3,
                "프로파일링 최적화 후 회귀를 막기 위해 어떤 성능 테스트/가드레일을 구축하시나요?",
                "성능 기준선, 부하 테스트 자동화, SLO 알람, 릴리즈 게이트"
        );
    }

    private void seedEngineeringQuestions() {
        Question q1 = saveRootQuestion(
                "Engineering",
                1,
                "SOLID 원칙을 실제 코드베이스에 적용해 유지보수성을 개선했던 사례를 설명해 주세요.",
                "SRP, OCP, DIP, 테스트 용이성, 변경 영향도"
        );
        Question q1f1 = saveFollowUpQuestion(
                q1,
                2,
                "현실적인 제약(일정, 레거시) 속에서 SOLID를 과도하게 적용하지 않기 위한 기준은 무엇인가요?",
                "실용주의, 점진 리팩토링, 복잡도 관리, 우선순위"
        );
        saveFollowUpQuestion(
                q1f1,
                3,
                "리팩토링 과정에서 기능 회귀를 막기 위한 테스트 전략을 구체적으로 설명해 주세요.",
                "단위 테스트, 통합 테스트, 계약 테스트, 회귀 테스트, 커버리지"
        );

        saveRootQuestion(
                "Engineering",
                1,
                "DDD 설계의 의미와 핵심 개념, 그리고 장점을 설명해주세요.",
                "도메인 중심 설계, Ubiquitous Language, Bounded Context, Aggregate, 유지보수성"
        );

        Question q2 = saveRootQuestion(
                "Engineering",
                2,
                "DDD를 활용해 도메인 모델링을 진행할 때 Entity, Value Object, Aggregate 경계를 어떻게 정하시나요?",
                "Ubiquitous Language, Aggregate, 불변성, 트랜잭션 경계, 도메인 이벤트"
        );
        Question q3 = saveRootQuestion(
                "Engineering",
                2,
                "물류 시스템에서 DDD를 적용할 때 가장 중요하게 생각하는 Bounded Context(경계)는 무엇인가요?",
                "Bounded Context, OMS, WMS, WCS, 재고 가용성, 물리적 실행, 이벤트 기반, 멱등성, Saga"
        );
        Question q4 = saveRootQuestion(
                "Engineering",
                2,
                "대규모 트래픽이 발생하는 물류 시스템에서 DB Lock을 최소화하기 위해 주로 사용하는 설계 패턴이 있나요?",
                "낙관적 락, 비동기 처리, 샤딩, Redis 분산락, 이벤트 소싱, 트랜잭션 분리"
        );
        setBestAnswer(
                q3,
                """
                        물류 시스템에서 **DDD(Domain-Driven Design)**를 적용할 때 가장 핵심적인 도전 과제는 **'현실의 물리적 움직임'과 '데이터의 논리적 일치'**를 어떻게 동기화하느냐라고 생각합니다.
                        1. Bounded Context(경계) 설정의 핵심 원칙
                        물류에서 가장 중요한 경계는 **'책임의 분리'**입니다.
                        OMS (주문 중심): 판매 채널로부터의 '약속'을 관리합니다. (클레임, 취소, 배송지 변경 등 비즈니스 로직 중심)
                        WMS (재고 중심): 창고 내부의 '자산'을 관리합니다. (로케이션, 가용 재고, 작업 효율 중심)
                        WCS (실행 중심): 물리적인 '장비'를 제어합니다. (컨베이어, 소터, AGV 등 하드웨어 최적화 중심)
                        핵심 답변: "제가 가장 중요하게 생각하는 경계는 **'재고 가용성(Inventory Availability)'**과 **'물리적 실행(Physical Execution)'**의 분리입니다. OMS는 판매 가능한 수량에 집중하고, WMS는 실제 위치한 재고에 집중하며, WCS는 그 재고를 이동시키는 물리적 명령에 집중해야 합니다. 이 경계가 모호해지면 특정 시스템의 장애가 전체 공급망의 마비로 이어지기 때문입니다."
                        2. 데이터 흐름과 트랜잭션 정합성 전략
                        OMS-WMS-WCS는 서로 다른 생명주기를 가집니다. 이를 하나의 트랜잭션으로 묶는 것은 불가능하며 위험합니다. 따라서 '결과적 정합성(Eventual Consistency)' 전략이 필요합니다.

                        ① 분리와 연결: 이벤트 주도 아키텍처 (EDA)
                        방법: 각 시스템을 강결합(Strong Coupling)된 API 호출이 아닌, 메시지 큐(Kafka, RabbitMQ 등)를 통한 이벤트 기반으로 연결합니다.
                        예시: OMS에서 '출고 지시' 이벤트가 발생하면 WMS가 이를 구독하여 작업을 생성하고, WMS에서 '피킹 완료' 이벤트가 발생하면 WCS가 설비를 가동합니다.
                        ② 정합성 보장: 트랜잭셔널 아웃박스 패턴 (Transactional Outbox)
                        방법: DB 업데이트와 이벤트 발행을 하나의 로컬 트랜잭션으로 묶어, 시스템 장애 시에도 이벤트 유실을 방지합니다.
                        용훈님의 강점 연결: "안성CDC 프로젝트에서 WCS 시뮬레이터를 통해 검증했듯, 네트워크 지연이나 설비 오류 시에도 데이터가 꼬이지 않도록 **멱등성(Idempotency)**을 보장하는 로직을 설계의 최우선으로 둡니다."
                        ③ 상태 동기화: 보상 트랜잭션 (Saga Pattern)
                        방법: 만약 WCS에서 설비 장애로 피킹이 실패했다면, 역방향 이벤트를 던져 WMS의 재고를 원복하고 OMS에 품절 알림을 보내는 방식입니다.

                        *****
                        저는 주문-재고-설비 실행의 단계를 명확한 Bounded Context로 나눕니다. 특히 WMS와 WCS 사이에는 **'작업 지시(Task)'**라는 개념을 명확히 두어, WMS는 '무엇을 할지'를 정하고 WCS는 '어떻게 움직일지'만 고민하게 설계합니다.

                        트랜잭션 정합성의 경우, 실시간성이 강한 물류 현장에서 2-Phase Commit은 성능 저하의 원인이 됩니다. 따라서 저는 이벤트 기반의 결과적 정합성을 선호합니다. 메세지 큐를 활용하되, 트랜잭셔널 아웃박스 패턴을 적용해 데이터 유실을 막고, 설비 측의 중복 신호에도 시스템이 안전하도록 멱등한 API 구조를 만드는 것이 가장 견고한 연결 방식이라고 생각합니다."
                        *****
                        """
        );
        setBestAnswer(
                q4,
                """
                        대규모 물류 시스템에서 DB Lock을 최소화하기 위해 낙관적 락(Optimistic Lock), 비동기 처리(메시지 큐), 데이터베이스 샤딩, Redis 기반 분산 락 등의 패턴을 주로 사용합니다. 핵심은 DB 직접 업데이트를 줄이고, 트랜잭션을 분리하여 병목을 방지하는 것입니다.
                        주요 설계 패턴 및 기술:
                        - 낙관적 락 (Optimistic Lock): 데이터 수정 시 버전(Version) 번호를 확인하여 갱신합니다. 충돌이 적은 상황에서 DB의 Lock을 걸지 않아 성능이 우수합니다.
                        - 비동기 메시지 큐 (Asynchronous Messaging): Kafka, RabbitMQ 등을 사용하여 주문/재고 처리 요청을 큐에 적재하고, 워커(Worker)가 순차적으로 처리하여 DB 부하를 평탄화합니다.
                        - DB 샤딩 (Sharding) 및 파티셔닝: 대용량 테이블을 여러 DB 인스턴스로 분산(Sharding)하거나 시간/지역 단위(Partitioning)로 나누어 Lock 경합 범위를 줄입니다.
                        - Redis 기반 분산 락 (Distributed Lock): 빠른 인메모리 DB인 Redis를 사용하여 분산 환경에서 원자성(Atomicity)을 보장하는 락을 구현하여 DB 직접 락을 우회합니다.
                        - 이벤트 소싱 (Event Sourcing): 상태 변경 내역을 이벤트로 저장하여 상태 갱신 대신 데이터 추가(Append) 방식으로 Lock을 최소화합니다.
                        이 패턴들을 조합하여 데이터 일관성을 유지하면서도 고속 처리가 가능하도록 설계합니다.
                        """
        );
        Question q2f1 = saveFollowUpQuestion(
                q2,
                2,
                "도메인 모델과 JPA 엔티티 설계가 충돌할 때 어떤 타협안을 선택하시나요?",
                "도메인 순수성, 영속성 분리, 어댑터 계층, 모델 왜곡 최소화"
        );
        saveFollowUpQuestion(
                q2f1,
                3,
                "Bounded Context 간 협업에서 모델 일관성을 유지하기 위한 계약 관리 방법을 설명해 주세요.",
                "context map, anti-corruption layer, 스키마 버저닝, 계약 테스트"
        );
    }

    private void seedRequestedInterviewBasics() {
        saveRootQuestion(
                "Database",
                1,
                "교착 상태(Deadlock)에 걸렸을 때 어떻게 해결하시겠습니까? 어떤 기술/전략을 사용하시나요?",
                "deadlock 탐지, 트랜잭션 순서 통일, 락 범위 축소, 재시도, 타임아웃"
        );
        saveRootQuestion(
                "Java",
                1,
                "ArrayList는 어떻게 동기화할 수 있나요?",
                "Collections.synchronizedList, CopyOnWriteArrayList, synchronized, thread-safe"
        );
        saveRootQuestion(
                "Java",
                1,
                "ArrayList와 LinkedList 중 LinkedList는 연결 구조인데도 왜 검색이 느린가요?",
                "임의 접근, 인덱스 접근 O(n), 캐시 지역성, 메모리 참조"
        );
        saveRootQuestion(
                "Java",
                1,
                "싱글턴 패턴의 동작 흐름과 구현 시 주의점을 설명해 주세요.",
                "private constructor, static instance, lazy initialization, thread-safe"
        );
        saveRootQuestion(
                "Java",
                1,
                "빌더 패턴의 동작 흐름과 장점을 설명해 주세요.",
                "Builder, 가독성, 불변 객체, 선택적 파라미터"
        );
        saveRootQuestion(
                "Java",
                1,
                "Java 컬렉션의 주요 종류를 설명해 주세요.",
                "List, Set, Map, Queue, Deque, 구현체"
        );
        saveRootQuestion(
                "Java",
                1,
                "컬렉션인 List, Set, Map의 차이점을 설명해 주세요.",
                "중복 허용, 순서 보장, key-value, 탐색 특성"
        );
        saveRootQuestion(
                "Spring",
                1,
                "쿠키(Cookie)와 세션(Session)의 차이를 설명해 주세요.",
                "client 저장, server 저장, 보안, 만료, 상태 관리"
        );
        saveRootQuestion(
                "Spring",
                1,
                "HTTP GET과 POST의 차이는 무엇이며, 캐시/기록 관점에서 어떤 차이가 있나요?",
                "멱등성, 캐시 가능, URL 노출, 브라우저 히스토리, request body"
        );
        saveRootQuestion(
                "System Design",
                1,
                "병렬 프로그래밍이란 무엇인가요? 세마포어와 뮤텍스의 차이도 설명해 주세요.",
                "parallelism, semaphore, mutex, 임계영역, 동기화"
        );
        saveRootQuestion(
                "System Design",
                1,
                "동기/비동기, 블로킹/논블로킹의 차이와 각각의 장단점을 설명해 주세요.",
                "sync/async, blocking/non-blocking, 처리량, 복잡도, 응답성"
        );
        saveRootQuestion(
                "System Design",
                1,
                "동기 방식과 blocking의 차이점을 설명해 주세요.",
                "제어 흐름, 호출 결과 대기, 스레드 점유, 개념 분리"
        );
        saveRootQuestion(
                "System Design",
                1,
                "비동기 방식과 non-blocking의 핵심 차이점과 이해를 돕는 비교 예시를 설명해 주세요.",
                "콜백/퓨처, 이벤트 루프, 즉시 반환, I/O 대기, 사례 비교"
        );
        saveRootQuestion(
                "System Design",
                1,
                "비동기 방식과 non-blocking의 관계, 그리고 동기 방식과 non-blocking의 관계를 설명해 주세요.",
                "orthogonal 개념, 조합 가능성, sync+non-blocking, async+blocking"
        );
        saveRootQuestion(
                "Database",
                1,
                "트랜잭션 격리 수준(Isolation Level)의 종류와 특징을 설명해 주세요.",
                "Read Uncommitted, Read Committed, Repeatable Read, Serializable"
        );
        saveRootQuestion(
                "Redis Cache",
                1,
                "Redis와 Memcached의 차이점을 설명해 주세요.",
                "자료구조, persistence, replication, memory management, use case"
        );
        saveRootQuestion(
                "Java",
                1,
                "배열(Array)과 LinkedList의 차이를 설명해 주세요.",
                "연속 메모리, 포인터 연결, 삽입/삭제, 접근 시간"
        );
        saveRootQuestion(
                "Spring",
                1,
                "JWT에 대해 간단히 설명해 주세요.",
                "header.payload.signature, stateless auth, token 검증, 만료"
        );
        saveRootQuestion(
                "Spring",
                1,
                "SQL Injection이란 무엇이며 어떻게 방어하나요?",
                "prepared statement, ORM, 입력 검증, least privilege"
        );
        saveRootQuestion(
                "JVM",
                1,
                "GC가 필요한 이유와 동작 방식을 설명해 주세요.",
                "heap 관리, mark-sweep, generational GC, stop-the-world"
        );
        saveRootQuestion(
                "Java",
                1,
                "오버라이딩(Overriding)과 오버로딩(Overloading)의 차이를 설명해 주세요.",
                "다형성, 메서드 시그니처, 상속, 컴파일/런타임"
        );
        saveRootQuestion(
                "Java",
                1,
                "클래스(Class)와 객체(Object)의 차이를 설명해 주세요.",
                "설계도, 인스턴스, 상태와 행위, 메모리"
        );
        saveRootQuestion(
                "Java",
                1,
                "Java 원시 타입(primitive type)의 종류와 각 바이트 크기를 설명해 주세요.",
                "byte/1, short/2, int/4, long/8, float/4, double/8, char/2, boolean"
        );
        saveRootQuestion(
                "Java",
                1,
                "동일성(Identity)과 동등성(Equality)의 차이와 예시를 설명해주세요",
                "==, equals, 참조 비교, 값 비교, hashCode 계약"
        );
        saveRootQuestion(
                "Java",
                1,
                "String, StringBuilder, StringBuffer의 차이를 설명해 주세요.",
                "immutable, mutable, thread-safe, 성능, synchronized"
        );
        saveRootQuestion(
                "Java",
                1,
                "Mutable 객체와 Immutable 객체의 차이를 설명해 주세요.",
                "상태 변경 가능성, thread safety, 사이드이펙트, 설계 안정성"
        );
        saveRootQuestion(
                "Spring",
                1,
                "Spring Web MVC의 DispatcherServlet 동작 원리를 간단히 설명해 주세요.",
                "front controller, handler mapping, handler adapter, view resolver, 흐름 제어"
        );
        saveRootQuestion(
                "JPA/ORM",
                1,
                "JPA 영속성 컨텍스트의 이점 5가지를 설명해 주세요.",
                "1차 캐시, 동일성 보장, 변경 감지, 지연 로딩, 쓰기 지연"
        );
        saveRootQuestion(
                "Spring",
                1,
                "@Transactional 전파(Propagation) 단계에 대해 설명해 주세요.",
                "REQUIRED, REQUIRES_NEW, SUPPORTS, NOT_SUPPORTED, MANDATORY, NEVER, NESTED"
        );
        saveRootQuestion(
                "JPA/ORM",
                1,
                "JPA를 사용하는 이유를 설명해 주세요.",
                "생산성, 객체지향 모델링, 유지보수성, DB 추상화, 트랜잭션 통합"
        );
    }

    private void applyContentAdjustments() {
        renameQuestionContent(
                "Java",
                "동일성(Identity)과 동등성(Equality)의 차이를 설명해 주세요.",
                "동일성(Identity)과 동등성(Equality)의 차이와 예시를 설명해주세요"
        );

        deleteQuestionTree(
                "Database",
                "MySQL InnoDB 엔진에서 Repeatable Read 격리 수준과 Phantom Read의 관계를 설명해 주세요."
        );

        deleteQuestionTree(
                "자기소개",
                "1분 자기소개를 해주세요. 어떤 강점을 가진 백엔드 엔지니어인지 중심으로 말씀해 주세요."
        );
        deleteQuestionTree(
                "자기소개",
                "이직(또는 지원) 이유를 간단히 말씀해 주세요."
        );
        deleteQuestionTree(
                "자기소개",
                "본인의 단점 하나와, 이를 개선하기 위해 어떤 노력을 했는지 말씀해 주세요."
        );

        updateBestAnswer(
                "JPA/ORM",
                "JPA 영속성 컨텍스트의 이점 5가지를 설명해 주세요.",
                """
                        JPA 영속성 컨텍스트(Persistence Context)는 엔티티를 영구 저장하는 가상의 DB 환경으로, 1차 캐시, 동일성 보장, 트랜잭션을 지원하는 쓰기 지연, 변경 감지(Dirty Checking), 지연 로딩을 통해 애플리케이션의 성능 향상과 객체 지향적 데이터 관리를 가능하게 합니다.
                        핵심 이점 5가지
                        1) 1차 캐시 (First-level Cache): 영속성 컨텍스트 내의 맵(Map)에 엔티티를 저장하여, 같은 트랜잭션 내에서 동일한 엔티티를 조회할 때 DB 접근을 최소화하고 성능을 최적화합니다.
                        2) 동일성 보장 (Identity Guarantee): 1차 캐시를 통해 같은 식별자(ID)를 가진 엔티티에 대해 == 비교가 항상 참(true)이 되도록 객체의 동일성을 보장합니다.
                        3) 트랜잭션을 지원하는 쓰기 지연 (Transactional Write-behind): 트랜잭션 commit 시점까지 쿼리를 DB로 보내지 않고 모아두었다가(쓰기 지연 SQL 저장소), 한 번에 반영하여 DB 인터랙션을 줄입니다.
                        4) 변경 감지 (Dirty Checking): 엔티티 수정 시 update() 메소드를 호출할 필요 없이, 엔티티의 데이터만 변경하면 영속성 컨텍스트가 스냅샷과 비교하여 자동으로 UPDATE SQL을 생성해 반영합니다.
                        5) 지연 로딩 (Lazy Loading): 엔티티가 실제 사용될 때까지 데이터베이스 조회를 미루어, 불필요한 쿼리 호출을 줄이고 성능을 향상시킵니다.
                        """
        );
    }

    private void renameQuestionContent(String topic, String oldContent, String newContent) {
        if (oldContent.equals(newContent)) {
            return;
        }

        var oldQuestion = questionRepository.findByTopicAndContent(topic, oldContent);
        if (oldQuestion.isEmpty()) {
            return;
        }

        var existingNew = questionRepository.findByTopicAndContent(topic, newContent);
        if (existingNew.isPresent()) {
            deleteQuestionTreeById(oldQuestion.get().getId());
            return;
        }

        Question question = oldQuestion.get();
        question.setContent(newContent);
        questionRepository.save(question);
    }

    private void deleteQuestionTree(String topic, String content) {
        questionRepository.findByTopicAndContent(topic, content)
                .ifPresent(question -> deleteQuestionTreeById(question.getId()));
    }

    private void deleteQuestionTreeById(Long rootId) {
        var allQuestions = questionRepository.findAll();
        java.util.Set<Long> idsToDelete = new java.util.HashSet<>();
        idsToDelete.add(rootId);

        boolean changed;
        do {
            changed = false;
            for (Question question : allQuestions) {
                Long parentId = question.getParentQuestionId();
                if (parentId != null && idsToDelete.contains(parentId) && idsToDelete.add(question.getId())) {
                    changed = true;
                }
            }
        } while (changed);

        questionRepository.deleteAllById(idsToDelete);
    }

    private void updateBestAnswer(String topic, String content, String bestAnswer) {
        questionRepository.findByTopicAndContent(topic, content).ifPresent(question -> {
            question.setBestAnswer(bestAnswer);
            questionRepository.save(question);
        });
    }

    private void setBestAnswer(Question question, String bestAnswer) {
        question.setBestAnswer(bestAnswer);
        questionRepository.save(question);
    }

    private Question saveRootQuestion(String topic, int difficultyLevel, String content, String expectedKeywords) {
        Question question = questionRepository.findByTopicAndContent(topic, content).orElseGet(Question::new);
        question.setTopic(topic);
        question.setParentQuestionId(null);
        question.setDifficultyLevel(difficultyLevel);
        question.setContent(content);
        question.setExpectedKeywords(expectedKeywords);
        return questionRepository.save(question);
    }

    private Question saveFollowUpQuestion(Question parent, int difficultyLevel, String content, String expectedKeywords) {
        Question question = questionRepository.findByTopicAndContent(parent.getTopic(), content).orElseGet(Question::new);
        question.setTopic(parent.getTopic());
        question.setDifficultyLevel(difficultyLevel);
        question.setParentQuestionId(parent.getId());
        question.setContent(content);
        question.setExpectedKeywords(expectedKeywords);
        return questionRepository.save(question);
    }
}
