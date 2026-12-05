-- Initial portfolio content, authored from the supplied resume (primary) and profile text.

-- Dates with day 01 are month-level sorting keys; the visible period preserves source precision.

-- No video or album seed posts. Flyway runs this once, so deleted posts stay deleted.

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('a41fb0ea-086e-579d-8d83-bda15c9f264f','about','수학적 사고로 문제를 정의하고, AI를 서비스로 연결합니다','박성철 · Park Sung Cheol | Search Intelligence Engineer','응용수학·인공지능·지능형로봇을 공부하며, 모델 연구와 웹 서비스 개발을 함께 경험하고 있습니다.','안녕하세요. 한양대학교 ERICA에서 응용수학을 주전공으로, 인공지능학과와 지능형로봇학과를 함께 공부하고 있는 박성철입니다.

시계열 예측, 컴퓨터비전, 추천 시스템을 연구하고, 모델의 결과를 사용자가 직접 활용할 수 있는 웹 서비스로 구현해 왔습니다. 문제를 데이터와 수학의 언어로 정리하는 과정부터 React 기반 사용자 화면, API와 데이터 저장 구조를 연결하는 과정까지 관심을 갖고 있습니다.

학부연구생으로 시작한 LSTM 연구는 KCI 등재 논문의 제1저자 경험으로 이어졌습니다. 이후 한국전기연구원 인턴, 기업 연계 프로젝트를 통해 연구와 실제 업무 사이의 접점을 넓혔습니다.

기술을 함께 배우는 환경도 중요하게 생각합니다. 인공지능학회 HYAI 학회장과 신입생 멘토로 활동하며, 지식을 나누고 구성원이 성장할 수 있는 기회를 만들어 왔습니다.','한양대학교 ERICA','2026-12-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('ddfcb481-33a3-5fc2-826b-d4c293ceced6','about','세 전공을 연결하는 학업','응용수학 · 인공지능 · 지능형로봇','수학적 기반 위에 AI 모델과 로봇·비전 응용을 연결하고 있습니다.','한양대학교 ERICA · 2021학번

주전공: 과학기술융합대학 응용수학과
제2전공: 소프트웨어융합대학 인공지능학과
제3전공: 공학대학 지능형로봇학과
부전공: ICT융합학부 미디어테크놀로지

학점: 3.97 / 4.5

수학에서 익힌 분석적 사고를 머신러닝과 딥러닝의 모델링에 적용하고, 로봇·비전 분야에서 실제 데이터와 문제를 다루는 경험을 쌓고 있습니다.','2021학번','2026-11-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('a378c5aa-b49e-5212-8ad5-fdb573ec243e','about','연구와 서비스를 만드는 기술','Tech Stack','Python·PyTorch 모델링과 React·TypeScript 기반 서비스 개발을 중심으로 작업합니다.','Frontend
React, TypeScript, JavaScript, Vite, Axios, Fetch API, PWA, TWA
문서 편집 UI: Quill, Markdown, KaTeX, PDF Export

Backend & Infrastructure
Python, FastAPI, Java, Spring Boot, Spring Security, REST API, Docker
MySQL, MariaDB, PostgreSQL, Supabase, Redis, ChromaDB

AI & Data
PyTorch, Scikit-learn, SciPy, OpenCV
시계열: LSTM, FFT
컴퓨터비전: ConvNeXt, EfficientNet, MobileNet, YOLO, DETR
언어·검색: BERT, CodeBERT, Sentence-Transformer, OCR, RAG
추천 시스템: GAT, DGCF

Languages
Python, TypeScript, JavaScript, Java, R, C','주요 사용 기술','2026-10-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('d24994e9-f1ff-5dda-b1dd-00085f36e61d','projects','LSTM 기반 복권 구매자의 행동분석','제1저자 · 모델 개발 및 실험 | 5인 팀','복권 구매 행동을 시계열로 분석하고 LSTM 모델로 연구했습니다.','복권 구매자의 행동을 시계열 데이터로 분석하는 연구입니다. 5인 팀에서 모델 개발과 실험을 담당했으며 Python, PyTorch, Scikit-learn, SciPy를 활용했습니다.

Intelligence and Computation Lab 학부연구생 활동과 연결해 연구를 진행했고, 「LSTM 기반 복권 구매자의 행동분석」 논문의 제1저자로 KCI 등재 실적을 쌓았습니다.','2024.12–2025.01','2025-01-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('d24994e9-f1ff-5dda-b1dd-00085f36e61d',0,'KCI 논문','https://www.kci.go.kr/kciportal/ci/sereArticleSearch/ciSereArtiView.kci?sereArticleSearchBean.artiId=ART003228579');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('263d463f-2c06-5ff1-9ae5-7021df12b082','projects','CNN 기반 복합기 조작부 상태 감지','모델 개발 및 실험 | 6인 팀 · 캐논코리아 연계','카메라 영상으로 복합기 조작부의 화면 상태를 식별하는 모델을 개발했습니다.','캐논코리아의 복합기 조작부를 카메라로 관찰하고, 화면 전환 과정에서 특정 상태를 식별하는 비전 시스템을 개발했습니다. 6인 팀에서 모델 개발과 실험을 담당했습니다.

EfficientNet, MobileNet, ConvNeXt 등 CNN 모델을 비교하며 조작부 상태 분류를 수행했습니다. Python, PyTorch, Torchvision, OpenCV를 사용했습니다.','2025.03–2025.06','2025-06-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('263d463f-2c06-5ff1-9ae5-7021df12b082',0,'GitHub','https://github.com/Qwmk-hub/Development-of-the-state-detection-system-of-the-operating-part-of-the-multi-function-machine-using-');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('d733c169-e245-56db-8baa-95be7e32b1fb','projects','MFCC 기반 코골이 탐지','팀장 · 기획 · 프론트엔드·백엔드 개발 | 4인 팀','소리의 특징을 추출해 코골이를 탐지하고 웹에서 활용하도록 연결했습니다.','MFCC 음성 특징과 MLP 모델을 활용해 코골이 여부를 탐지하는 프로젝트입니다. 팀장으로서 프로젝트 기획, 팀원 역할 배분, 프론트엔드·백엔드 개발과 AI 모델 연동을 담당했습니다.

Python, TypeScript, React, Flask, Scikit-learn, Librosa를 사용해 모델의 탐지 결과를 사용자가 확인할 수 있는 앱으로 연결했습니다.

2025 SW/ICT/AI 종합 학술대회 수리데이터사이언스 세션에서 최우수상을 받았습니다.','2025.03–2025.06','2025-06-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('d733c169-e245-56db-8baa-95be7e32b1fb',0,'GitHub','https://github.com/Qwmk-hub/snoring_app');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('03bfb792-61b1-509b-86d3-f50b947530b0','projects','YOLO 기반 Box Depalleting 로봇 시스템','모델 개발 및 실험 | 3인 팀','로봇의 박스 인식을 위한 비전 모델과 실험을 수행했습니다.','YOLO 기반 객체 인식을 로봇의 Box Depalleting 작업에 연결하는 프로젝트입니다. 3인 팀에서 모델 개발과 실험을 맡았습니다.

Python, PyTorch, YOLO, OpenCV, SciPy, Blender를 활용했습니다. 교육부·한국연구재단·COSS 대회에서 COSS 협의회장상을 받았습니다.','2025.03–2025.06','2025-06-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('03bfb792-61b1-509b-86d3-f50b947530b0',0,'GitHub','https://github.com/Qwmk-hub/Box-Depalleting');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('e5492dba-0e37-5dd8-b6c0-9f791fe3b346','projects','PCA 기반 행동분류','알고리즘 개발 및 실험 | 5인 팀','운동 데이터를 분석하고 행동 분류 모델을 실험했습니다.','운동 데이터의 특징을 분석하고 PCA를 활용해 행동을 분류하는 프로젝트입니다. 5인 팀에서 알고리즘 개발과 실험을 담당했습니다.

Python, Scikit-learn, mplot3d를 사용해 데이터를 분석하고 분류 결과를 살펴봤습니다. 지능형로봇사업단 WE-MEET 경진대회에서 우수상을 받았습니다.','2025.09–2025.12','2025-12-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('e5492dba-0e37-5dd8-b6c0-9f791fe3b346',0,'GitHub','https://github.com/Qwmk-hub/ml_project/tree/sungcheol');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('0c07c72c-04fb-599d-b6bf-0351810edf7e','projects','LSTM 기반 전력 사용량 예측','개인 프로젝트 · 모델 개발 및 실험 | 한국전기연구원','날짜별 전력 사용 패턴을 학습해 향후 전력량을 예측했습니다.','전력 사용량의 변동을 시계열로 분석하고 LSTM 모델로 향후 사용량을 예측하는 프로젝트입니다. 한국전기연구원 인턴 기간에 수행했습니다.

날짜별 패턴을 파악하고 전력량 예측을 비용 계획에 활용할 수 있도록 모델을 개발했습니다. 이전 논문 연구에서 익힌 시계열 모델링을 실무 문제에 적용한 경험입니다.

사용 기술: Python, PyTorch, Scikit-learn, SciPy, LSTM, FFT','2026.01–2026.02','2026-02-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('0c07c72c-04fb-599d-b6bf-0351810edf7e',0,'GitHub','https://github.com/Qwmk-hub/KERI-ERICA-2025-winter-project-main/tree/main/LSTM-project');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('afd0e6b7-5b87-5eed-a8fe-d7af0f97a753','projects','비전 기반 혈구 탐색 및 분류','딥러닝 엔지니어 · 풀스택 개발 | 4인 팀','현미경 이미지에서 혈구를 탐색하고 분류하는 모델과 웹 서비스를 구현했습니다.','적혈구, 낫모양적혈구, 혈소판, 백혈구가 포함된 이미지를 탐지·분류해 연구자의 관찰을 돕는 프로젝트입니다. 딥러닝 모델과 웹 서비스를 함께 개발했습니다.

CNN, YOLO, DETR 계열을 비교했습니다. ConvNeXt, EfficientNet, MobileNet, ResNet50, YOLOv5·v8·v11, RT-DETR, RF-DETR 등을 실험했고, ConvNeXt로 작은 백혈구와 혈소판을 탐색하는 결과를 확인했습니다.

프론트엔드는 React·TypeScript, 백엔드는 Python·FastAPI를 활용했습니다. 2026년 IC-PBL 엑셀런스상을 받았습니다.','2026.03–2026.06','2026-06-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('afd0e6b7-5b87-5eed-a8fe-d7af0f97a753',0,'서비스','https://role-roll.github.io/Role-Roll-frontend/');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('afd0e6b7-5b87-5eed-a8fe-d7af0f97a753',1,'Frontend','https://github.com/Qwmk-hub/Role-Roll-frontend');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('afd0e6b7-5b87-5eed-a8fe-d7af0f97a753',2,'Backend','https://github.com/Qwmk-hub/Role-Roll-backend');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('8b88d3b0-62cc-5ec2-81be-f07ad83410b3','projects','AI 기반 업무 문서 요약 및 편집 시스템','프론트엔드 개발 | 6인 팀 · 롯데이노베이트 연계','OCR·RAG 기반 문서 도우미와 문서 편집 화면을 연결했습니다.','팀의 문서 작성 방식에 맞춰 업무 문서 작성을 돕는 서비스입니다. 팀장의 문서를 바탕으로 RAG 기반 응답을 제공하는 챗봇과 OCR 기반 문서 요약 기능을 활용합니다.

6인 팀에서 프론트엔드 개발을 담당했습니다. React·TypeScript로 문서 편집 환경을 구현하고, Quill, Markdown, KaTeX, PDF Export와 PWA·TWA를 활용했습니다.

서비스 기술에는 Python, FastAPI, ChromaDB, MariaDB, Redis, Docker가 포함됩니다. 2026 소프트웨어 캡스톤 디자인 대회에서 75팀 중 5등으로 우수상을 받았습니다.','2025.07–2026.06','2026-06-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('8b88d3b0-62cc-5ec2-81be-f07ad83410b3',0,'서비스','https://www.show-gy.com/');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('8b88d3b0-62cc-5ec2-81be-f07ad83410b3',1,'GitHub','https://github.com/Qwmk-hub/show-gy-frontend');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('f14afb8f-f080-5482-b7d3-08601a31fa96','projects','소상공인을 위한 AI 비서 서비스','시스템 아키텍처 · 풀스택 · 정책 비서 개발 | 4인 팀','여러 AI 모델과 검색·데이터 서비스를 연결해 소상공인의 업무를 돕습니다.','소상공인을 위한 AI 비서 서비스로, 4인 팀에서 시스템 아키텍처 설계, 프론트엔드·백엔드 개발, 정책 비서 개발과 AI 모델·서비스 연동을 담당했습니다.

React·TypeScript·Vite와 Java·Spring Boot·Spring Security를 사용하고, PostgreSQL, Supabase, REST API, gRPC, SerpAPI, NAVER Cloud를 연결했습니다.

Search-R1, SCRABLE, HyperCLOVA X, Chronos 등 모델·프레임워크를 활용했습니다. 네이버 기업 연계 프로젝트로 진행했으며 한국 인공지능 소프트웨어산업협회장상을 받았습니다.','2025.09–2026.11','2026-11-27',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('f14afb8f-f080-5482-b7d3-08601a31fa96',0,'서비스','https://america.show-gy.com/');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('1ec2f0f9-e52a-590c-95a2-383575ba807d','projects','동적 그래프 협업 필터링 기반 사용자 맞춤형 추천','모델 개발 및 실험 | 3인 팀','그래프와 텍스트 표현을 활용해 사용자 맞춤형 추천 모델을 연구했습니다.','시간에 따라 달라지는 사용자 특성을 추천에 반영하기 위한 동적 그래프 협업 필터링 프로젝트입니다. 3인 팀에서 모델 개발과 실험을 담당했습니다.

Python, PyTorch, Sentence-Transformer, Empath를 활용했습니다. DGCF, GAT, Sentence-BERT, Time-LSTM, JODIE, MLP 등 모델을 검토하며 사용자 표현과 추천 모델을 실험했습니다.','2025.09–2026.11','2026-11-27',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('39cef5c5-407a-5596-b703-73dba4668cf3','projects','미국 물류 운송 데이터 기반 비용 예측','머신러닝 엔지니어 · 풀스택 개발','도시별 물류 데이터로 다음 연도의 운송 비용을 예측했습니다.','미국 주요 도시의 트럭 운송량과 관련 지표를 바탕으로 운송 비용을 예측하는 프로젝트입니다. 무게, 가격, GDP, 유가 등을 입력으로 사용해 다음 연도의 운송금액을 예측했습니다.

XGBoost, CatBoost, Random Forest, LightGBM 모델을 비교하고, JavaScript·Python·FastAPI로 모델을 활용할 수 있는 서비스를 구성했습니다.','2026년 1학기','2026-06-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('39cef5c5-407a-5596-b703-73dba4668cf3',0,'Frontend','https://github.com/Qwmk-hub/nomad-frontend');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('39cef5c5-407a-5596-b703-73dba4668cf3',1,'Backend','https://github.com/Qwmk-hub/nomad-backend');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('39cef5c5-407a-5596-b703-73dba4668cf3',2,'Model','https://github.com/Qwmk-hub/nomad-AI');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('7f120875-9f00-5ab1-acc4-9b89f635853d','projects','수강생 데이터 기반 수료 여부 예측','머신러닝 엔지니어 · 데이콘','이전 기수의 학습 패턴을 바탕으로 다음 기수의 수료 여부를 분류했습니다.','9기 수강생의 강의 수강 수, 관심 분야, 진로 등 학습·행동 패턴을 활용해 10기 수강생의 수료 여부를 예측하는 이진 분류 프로젝트입니다.

CatBoost와 Random Forest를 활용해 데이터를 학습하고 수료 여부 예측 모델을 실험했습니다.','2026.02','2026-02-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('7f120875-9f00-5ab1-acc4-9b89f635853d',0,'GitHub','https://github.com/Qwmk-hub/dacon-project');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('3075d18e-5617-564c-9b15-0eb1cc59eca5','projects','AI Agent 행동 의사결정 예측','딥러닝 엔지니어 · 데이콘','개발 상황을 바탕으로 AI Agent의 다음 행동을 예측하는 모델을 실험했습니다.','AI Agent 행동(Action) 의사결정 예측 챌린지에 참여했습니다. 개발 과정의 맥락을 모델이 이해하고 다음 의사결정을 예측하도록 구성했습니다.

BERT, CodeBERT, DistilBERT 계열을 활용했으며, 코드와 언어 정보를 표현하는 CodeBERT 기반 접근을 실험했습니다.','2026.07','2026-07-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('bba04d26-b812-5add-9921-2664d196e42f','projects','지하철 승하차 인원과 상권 활성화의 관계 분석','데이터 분석 · 개발','시간대별 유동 인구와 상권의 관계를 살펴보고 마케팅 방향을 탐색했습니다.','지하철의 시간대별 승하차 인원과 주변 상권 활성화의 관계를 분석했습니다. 유동 인구의 변화와 상권의 움직임을 함께 살펴보며 광고와 마케팅 전략을 위한 방향을 탐색했습니다.','2024년 1학기','2024-06-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('bba04d26-b812-5add-9921-2664d196e42f',0,'GitHub','https://github.com/Qwmk-hub/An-Analysis-of-the-Relationship-between-the-number-of-Subway-Cars-and-the-Revitalization-of-the-Comm');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('e246fb2f-3012-513d-aefe-144ea622f31c','projects','NYPC 게임 전략 알고리즘','알고리즘 개발 · 버섯게임 & 요트다이스','상대 전략과 점수 구조를 분석해 코드 배틀 알고리즘을 구현했습니다.','버섯게임과 요트다이스를 대상으로 전략 알고리즘을 개발했습니다. 버섯게임에서는 상대의 선택을 유도하고 더 많은 영역을 확보하는 방법을 탐색했습니다.

요트다이스에서는 점수 조합의 우선순위를 설정해 높은 족보를 확보하도록 의사결정 규칙을 설계했습니다. 상대 코드와의 대결을 통해 전략의 약점을 점검했습니다.','2025.07–2025.08','2025-08-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('e246fb2f-3012-513d-aefe-144ea622f31c',0,'GitHub','https://github.com/Qwmk-hub/NYPC');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('fbf3cada-440b-5eda-a4b8-5a3b3b4718b1','projects','NYPC 거점 점령 전략 알고리즘','알고리즘 개발 · AI Agent','건설·이동·전투·자원 수급을 연결하는 전략을 구현했습니다.','거점을 확보하고 병력을 증강하며 자원을 수급해 상대 기지를 공략하는 게임 알고리즘을 구현했습니다.

건설, 이동, 전투, 자원 수급의 선택을 현재 상황에 맞게 조합하고, AI Agent를 활용해 전장 상황을 파악하고 다음 전략을 탐색했습니다.','2026.07','2026-07-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('fbf3cada-440b-5eda-a4b8-5a3b3b4718b1',0,'GitHub','https://github.com/Qwmk-hub/nypc-next-nation');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('5bb59897-bb96-5ff6-bd0f-0e7e2d8b2470','awards','한국 인공지능 소프트웨어산업협회장상','소상공인을 위한 AI 비서 서비스','네이버 기업 연계 AI 비서 프로젝트로 수상했습니다.','네이버 기업 연계 AI 비서 프로젝트로 수상했습니다.

시스템 아키텍처 설계부터 프론트엔드·백엔드, 정책 비서 개발과 AI 서비스 연동까지 담당한 프로젝트입니다.','2026.11','2026-11-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('38b0a39d-eb0f-5709-9b7f-a3060a14ce0d','awards','IC-PBL 엑셀런스상','비전 기반 혈구 탐색 및 분류','혈구 이미지 탐색·분류 모델과 서비스 개발 프로젝트로 수상했습니다.','혈구 이미지 탐색·분류 모델과 서비스 개발 프로젝트로 수상했습니다.

CNN, YOLO, DETR 모델을 비교하고, 연구자가 이미지를 확인할 수 있는 웹 서비스를 함께 구현했습니다.','2026.09','2026-09-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('87832e0e-2fcc-5701-8456-33f94d912e89','awards','소프트웨어 캡스톤 디자인 대회 우수상','75팀 중 5등 · AI 기반 업무 문서 요약 및 편집 시스템','롯데이노베이트 연계 문서 서비스 프로젝트로 우수상을 받았습니다.','롯데이노베이트 연계 문서 서비스 프로젝트로 우수상을 받았습니다.

6인 팀에서 프론트엔드 개발을 담당하며 문서 편집 UI와 AI 기반 요약·응답 기능을 연결했습니다.','2026.06','2026-06-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('1aef687a-f8e7-524f-b2f0-0aa27a841d4a','awards','COSS 협의회장상','교육부·한국연구재단·COSS 대회','AI 로보틱스를 위한 비전 애플리케이션 개발로 수상했습니다.','AI 로보틱스를 위한 비전 애플리케이션 개발로 수상했습니다.

YOLO 기반 Box Depalleting 로봇 시스템의 모델 개발과 실험을 담당했습니다.','2026.01','2026-01-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('6ca7da52-4a2c-58c9-b1c0-20f5d7ed362b','awards','SW/ICT/AI 종합 학술대회 최우수상','수리데이터사이언스 세션 · MFCC 기반 코골이 탐지','음성 특징을 활용한 코골이 탐지 프로젝트로 최우수상을 받았습니다.','음성 특징을 활용한 코골이 탐지 프로젝트로 최우수상을 받았습니다.

팀장으로 프로젝트를 기획하고 프론트엔드·백엔드와 AI 모델을 연결했습니다.','2025.12','2025-12-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('d8c7d5c9-10bf-5e26-a1cd-89d4c7199c5c','awards','한양또래튜터링 우수상','자료구조 및 알고리즘 설계 튜터링','신입생 3명을 대상으로 진행한 튜터링으로 우수상을 받았습니다.','신입생 3명을 대상으로 진행한 튜터링으로 우수상을 받았습니다.

자료구조와 알고리즘의 개념을 함께 학습하고 문제 해결 과정을 설명하는 튜터링을 진행했습니다.','2025.12','2025-12-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('8014d9f1-dda8-5148-97ab-61f6fe668517','awards','WE-MEET 경진대회 우수상','지능형로봇사업단 · 운동 데이터 기반 행동분류','운동 데이터 분석과 행동 분류 모델 프로젝트로 수상했습니다.','운동 데이터 분석과 행동 분류 모델 프로젝트로 수상했습니다.

PCA 기반 행동분류 프로젝트에서 알고리즘 개발과 실험을 담당했습니다.','2025.12','2025-12-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('bd5d1545-1992-5e5e-b67b-f8d161d9507e','activities','한양대학교 ERICA 국제팀','근로 장학생','2026 Winter School 지원자 관리 업무를 자동화하고 있습니다.','2026 Winter School의 약 200명 지원자를 대상으로 Google Apps Script 기반 자동화 시스템을 구축했습니다. 국제팀의 지원자 관리 업무를 지원하며 반복 업무를 정리하고 자동화하는 경험을 쌓고 있습니다.','2026.09–2026.12','2026-12-01',TRUE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('61f7da25-2e25-5545-87fe-4f5fab65b5a5','activities','DataScience Lab 학부연구생','추천 시스템 논문 리뷰','추천 시스템 관련 논문을 읽고 모델의 구조와 접근 방법을 연구했습니다.','추천 시스템 분야의 논문을 리뷰하며 사용자와 아이템의 표현, 그래프 기반 접근, 시간에 따른 정보 변화 등을 공부했습니다. 모델의 전제와 실험 방법을 정리하며 추천 시스템 연구의 기반을 쌓았습니다.','2026.03–2026.09','2026-09-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('fb63b3bd-d95d-5da2-ac8f-8b3a68cf8439','activities','마그론 인턴','풀스택 개발 · 디지털 마케팅','자성유체 기업의 웹사이트와 검색 기반 홍보 시스템을 개발했습니다.','자성유체 기업 웹사이트의 풀스택 개발을 진행했습니다. Google Ads 기반 디지털 마케팅과 검색 노출을 위한 홍보 시스템 구축을 경험하며 웹 개발과 사용자 유입을 함께 고려했습니다.','2026.07–2026.08','2026-08-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('fb63b3bd-d95d-5da2-ac8f-8b3a68cf8439',0,'GitHub','https://github.com/Qwmk-hub/magron-project-frontend');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('286e66a0-87e6-5ae4-b793-d9dd002a2fe4','activities','롯데이노베이트 산학협력 캡스톤','프론트엔드 개발','OCR 기반 문서 요약·편집 시스템의 사용자 화면을 개발했습니다.','AI 기반 업무 문서 요약 및 편집 시스템에서 프론트엔드 개발을 담당했습니다. React·TypeScript 기반으로 문서 편집과 AI 기능을 연결하고, PWA·TWA와 문서 내보내기 기능을 활용했습니다.','2025.07–2026.06','2026-06-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('b12789c9-f430-557d-ac14-71ff2ec79abf','activities','한국전기연구원 인턴','딥러닝 모델 개발','LSTM 기반 전력 사용량 예측 모델을 개발했습니다.','전력 사용 데이터에서 날짜별 시계열 패턴을 분석하고 LSTM 기반 예측 모델을 개발했습니다. 학부 연구에서 익힌 모델링 경험을 실무 데이터에 적용했습니다.','2026.01–2026.02','2026-02-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('73ad7e0b-16c6-5192-b04a-5336ae905a8d','activities','Intelligence and Computation Lab 학부연구생','시계열 모델 연구','LSTM 연구와 모델 실험을 수행하고 KCI 논문을 제1저자로 작성했습니다.','PyTorch 기반 모델 개발과 실험을 수행했습니다. LSTM 기반 복권 구매자의 행동분석 연구를 진행하고 KCI 등재 논문의 제1저자로 참여했습니다.','2024.07–2025.02','2025-02-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('495c97f3-3f0c-5698-9ce7-aaf0f08b9ae2','leadership','함께 배우는 AI 커뮤니티, HYAI','인공지능학회 학회장','232명 규모의 학회를 운영하며 14명의 임원진을 이끌고 있습니다.','인공지능학회 HYAI 학회장으로 학회 운영과 관리를 담당하고 있습니다. 232명 규모의 학회와 14명의 임원진이 함께 활동하는 조직을 이끌고 있습니다.

AI 스터디, 세미나, 학술 활동, 초청 강연, MT 등 다양한 프로그램을 운영합니다. 학술·기획·홍보·디자인 4개 부서의 협업을 조율하고 행사 운영을 총괄합니다.

누적 1,043명의 학회원을 이끄는 커뮤니티의 경험을 바탕으로, 구성원이 지식을 나누고 함께 성장할 수 있는 환경을 만들어 가고 있습니다.','2026.01–2026.12','2026-12-01',TRUE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('495c97f3-3f0c-5698-9ce7-aaf0f08b9ae2',0,'HYAI 웹사이트','https://hyai.kr/');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('4300cb79-89f4-5826-8132-75423dc8140e','leadership','신입생의 첫 대학 생활을 함께하다','라이온스칼리지 드림리더 부대표','약 400명의 자율전공학부 신입생을 대상으로 멘토링 운영을 지원했습니다.','라이온스칼리지 드림리더 부대표로 약 400명의 자율전공학부 신입생을 위한 멘토링과 학업·진로 지도를 지원했습니다.

신입생이 학교생활에 적응하고 자신의 진로를 탐색할 수 있도록 돕고, 멘토링 프로그램 운영을 보조했습니다. 후배의 질문을 듣고 함께 방향을 찾는 경험을 쌓았습니다.','2025.01–2025.12','2025-12-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('4300cb79-89f4-5826-8132-75423dc8140e',0,'활동 소개','https://blog.naver.com/hyerica4473/223776608488');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('37b2b067-d320-5c50-8ab3-7e7b65252df5','leadership','창업의 기회를 학우들에게 전하다','라이온스타 서포터즈 기획팀','창업교육센터의 프로그램 홍보와 행사 기획을 지원했습니다.','한양대학교 ERICA 창업교육센터의 라이온스타 서포터즈 기획팀으로 활동했습니다.

재학생에게 창업 교육 프로그램을 알리고 홍보영상과 행사 기획을 통해 참여를 돕는 활동을 진행했습니다. 정보를 전달하는 방식과 행사 운영 과정을 함께 경험했습니다.','2025.09–2026.02','2026-02-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('37b2b067-d320-5c50-8ab3-7e7b65252df5',0,'라이온스타 Instagram','https://www.instagram.com/hy_lionstar/');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('fff8e0fe-1bab-59fe-b9d1-23f32f70d134','etc','LSTM 기반 복권 구매자의 행동분석','KCI 등재 논문 · 제1저자','학부 연구를 논문으로 정리한 경험입니다.','LSTM 기반 복권 구매자의 행동분석 연구를 진행하고 KCI 등재 논문의 제1저자로 참여했습니다.

모델 개발과 실험을 통해 얻은 내용을 논문으로 정리하며, 문제 정의와 실험 결과를 전달하는 연구 과정을 경험했습니다.','2025','2025-02-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('fff8e0fe-1bab-59fe-b9d1-23f32f70d134',0,'KCI 논문 보기','https://www.kci.go.kr/kciportal/ci/sereArticleSearch/ciSereArtiView.kci?sereArticleSearchBean.artiId=ART003228579');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('00bbbed7-0a41-5754-b415-f67dd0942d64','etc','학생의 속도에 맞춘 수학 지도','수학학원 강사 및 조교','약 60명의 중·고등학생을 대상으로 수학 지도와 학습 관리를 담당했습니다.','중·고등학생 약 60명을 대상으로 수학을 지도하고 개별 학습 상황을 관리했습니다.

학생마다 다른 이해 수준과 학습 속도를 살피며 설명하는 방법을 고민했습니다. 이 경험은 이후 튜터링과 신입생 멘토링 활동의 바탕이 되었습니다.','2021.04–2022.03 / 2023.11–2025.12','2025-12-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('f7b7c29d-b25a-5642-aaf8-c2b7c937f811','etc','대한민국 육군 병장 만기전역','11사단 복무 · 국군유해발굴단 파견','군 복무를 마치고 학업과 연구 활동을 이어갔습니다.','대한민국 육군 11사단에서 복무하고 병장으로 만기전역했습니다. 복무 중 국군유해발굴단 파견 활동을 수행했습니다.','2022.04–2023.10','2023-10-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES('7c443449-ae72-55d2-86ee-d393ed18fa95','contact','함께 이야기하고 싶은 일이 있다면','Contact · 박성철','AI 연구, 서비스 개발, 커뮤니티 활동에 관한 연락을 기다립니다.','Email: qwmk1025@hanyang.ac.kr
Phone: 010-8766-3812
Location: 안산, 한양대학교 ERICA

관심 있는 연구나 프로젝트, 함께 나누고 싶은 경험이 있다면 연락해 주세요.','Contact','2026-12-01',FALSE,0,'2026-12-05T00:00:00Z','2026-12-05T00:00:00Z');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('7c443449-ae72-55d2-86ee-d393ed18fa95',0,'이메일','mailto:qwmk1025@hanyang.ac.kr');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('7c443449-ae72-55d2-86ee-d393ed18fa95',1,'전화','tel:01087663812');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('7c443449-ae72-55d2-86ee-d393ed18fa95',2,'LinkedIn','https://www.linkedin.com/in/sungcheol1025/');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('7c443449-ae72-55d2-86ee-d393ed18fa95',3,'GitHub','https://github.com/Qwmk-hub');

INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES('7c443449-ae72-55d2-86ee-d393ed18fa95',4,'Instagram','https://www.instagram.com/sung_cheol_02/');
