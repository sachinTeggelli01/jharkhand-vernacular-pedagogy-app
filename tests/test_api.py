from __future__ import annotations

import sys
from pathlib import Path
from typing import List

import httpx
import pytest
import pytest_asyncio
from sqlalchemy.orm import sessionmaker

REPO_ROOT = Path(__file__).resolve().parent.parent
BACKEND_DIR = REPO_ROOT / "backend"
if str(BACKEND_DIR) not in sys.path:
    sys.path.insert(0, str(BACKEND_DIR))

from config import Settings  # noqa: E402
from database import Base, create_app_engine, get_db  # noqa: E402
from main import (  # noqa: E402
    app,
    get_bhashini_service,
    get_flashcard_service,
    get_worksheet_service,
)
from schemas import (  # noqa: E402
    ConceptSummary,
    DifficultyLevel,
    FillInBlankQuestion,
    FlashcardDeckOutput,
    GeneratedFlashcardItem,
    GeneratedMode,
    MatchPair,
    McqQuestion,
    ShortAnswerQuestion,
    TrueFalseQuestion,
    VocabularyItem,
    WorksheetMetadata,
    WorksheetResponse,
)
from services.bhashini_service import BhashiniService, BhashiniTimeoutError  # noqa: E402
from services.flashcard_service import FlashcardService  # noqa: E402
from services.language_utils import detect_language_code  # noqa: E402
from services.worksheet_service import WorksheetService  # noqa: E402


def _build_sample_worksheet(
    src: str,
    tgt: str,
    title_src: str,
    title_tgt: str,
    summary_src: str,
    summary_tgt: str,
    grade: int = 3,
    difficulty: DifficultyLevel = DifficultyLevel.MEDIUM,
) -> WorksheetResponse:
    return WorksheetResponse(
        metadata=WorksheetMetadata(
            sheet_id=0,
            title_source=title_src,
            title_target=title_tgt,
            source_language=src,
            target_language=tgt,
            grade=grade,
            difficulty=difficulty,
            estimated_minutes=15,
            generated_mode=GeneratedMode.ONLINE_AI,
        ),
        concept_summary=ConceptSummary(
            summary_source=summary_src,
            summary_target=summary_tgt,
        ),
        vocabulary_bridge=[
            VocabularyItem(term_source="जड़", term_target="मूळ", pronunciation_hint="mool", meaning_target="मातीतून पाणी शोषणारा भाग"),
            VocabularyItem(term_source="तना", term_target="खोड", pronunciation_hint="khod", meaning_target="वनस्पतीला आधार देणारा भाग"),
            VocabularyItem(term_source="पत्ती", term_target="पान", pronunciation_hint="paan", meaning_target="सूर्यप्रकाशात अन्न तयार करणारा भाग"),
            VocabularyItem(term_source="फूल", term_target="फूल", pronunciation_hint="phool", meaning_target="रंगीबेरंगी भाग ज्यापासून फळ बनते"),
        ],
        mcq_questions=[
            McqQuestion(
                id="mcq_1",
                question_source="पौधे के लिए भोजन कौन बनाता है?",
                question_target="वनस्पतीसाठी अन्न कोण बनवते?",
                options_source=["जड़", "पत्ती", "पत्थर", "हवा"],
                options_target=["मूळ", "पान", "दगड", "हवा"],
                correct_index=1,
                explanation_source="हरी पत्तियाँ सूर्य के प्रकाश से भोजन बनाती हैं।",
                explanation_target="हिरवी पाने सूर्यप्रकाशातून अन्न तयार करतात.",
            ),
            McqQuestion(
                id="mcq_2",
                question_source="जड़ मिट्टी से क्या खींचती है?",
                question_target="मूळ मातीतून काय शोषते?",
                options_source=["पानी", "धूप", "कागज़", "लोहा"],
                options_target=["पाणी", "ऊन", "कागद", "लोखंड"],
                correct_index=0,
                explanation_source="जड़ पौधे के लिए पानी और पोषक तत्व खींचती है।",
                explanation_target="मूळ वनस्पतीसाठी पाणी आणि पोषक द्रव्ये शोषते.",
            ),
            McqQuestion(
                id="mcq_3",
                question_source="पौधे को सीधा कौन खड़ा रखता है?",
                question_target="वनस्पतीला सरळ उभे कोण ठेवते?",
                options_source=["बादल", "तना", "रेत", "चाँद"],
                options_target=["ढग", "खोड", "वाळू", "चंद्र"],
                correct_index=1,
                explanation_source="तना पौधे को सहारा देता है।",
                explanation_target="खोड वनस्पतीला आधार देते.",
            ),
        ],
        fill_in_blanks=[
            FillInBlankQuestion(
                id="fib_1",
                sentence_source="____ मिट्टी के नीचे बढ़ती है।",
                sentence_target="____ मातीच्या खाली वाढते.",
                answer_source="जड़",
                answer_target="मूळ",
                hint_bank=["मूळ", "पान", "फूल", "बी"],
            ),
            FillInBlankQuestion(
                id="fib_2",
                sentence_source="हरी ____ धूप में भोजन बनाती है।",
                sentence_target="हिरवे ____ सूर्यप्रकाशात अन्न बनवते.",
                answer_source="पत्ती",
                answer_target="पान",
                hint_bank=["मूळ", "पान", "खोड", "फळ"],
            ),
            FillInBlankQuestion(
                id="fib_3",
                sentence_source="____ से नया पौधा उगता है।",
                sentence_target="____ पासून नवीन रोप उगवते.",
                answer_source="बीज",
                answer_target="बी",
                hint_bank=["बी", "दगड", "वाळू", "हवा"],
            ),
        ],
        match_pairs=[
            MatchPair(id="m1", left_source="जड़", right_target="मूळ"),
            MatchPair(id="m2", left_source="तना", right_target="खोड"),
            MatchPair(id="m3", left_source="पत्ती", right_target="पान"),
            MatchPair(id="m4", left_source="बीज", right_target="बी"),
        ],
        true_false=[
            TrueFalseQuestion(
                id="tf_1",
                statement_source="पौधों को बढ़ने के लिए सूरज की रोशनी चाहिए।",
                statement_target="वनस्पतींना वाढण्यासाठी सूर्यप्रकाश लागतो.",
                is_true=True,
                explanation_target="सूर्यप्रकाशाशिवाय पाने अन्न तयार करू शकत नाहीत.",
            ),
            TrueFalseQuestion(
                id="tf_2",
                statement_source="जड़ आकाश में उड़ती है।",
                statement_target="मूळ आकाशात उडते.",
                is_true=False,
                explanation_target="मूळ जमिनीखाली मातीत वाढते.",
            ),
        ],
        short_answers=[
            ShortAnswerQuestion(
                id="sa_1",
                question_source="प्रकाश संश्लेषण क्या है?",
                question_target="प्रकाशसंश्लेषण म्हणजे काय?",
                model_answer_source="सूरज की रोशनी से पत्तियों द्वारा भोजन बनाने की प्रक्रिया प्रकाश संश्लेषण है।",
                model_answer_target="सूर्यप्रकाशाच्या मदतीने पाने अन्न तयार करतात त्याला प्रकाशसंश्लेषण म्हणतात.",
            ),
            ShortAnswerQuestion(
                id="sa_2",
                question_source="तना पौधे की कैसे मदद करता है?",
                question_target="खोड वनस्पतीला कशी मदत करते?",
                model_answer_source="तना पौधे को सहारा देता है और पानी पत्तियों तक पहुँचाता है।",
                model_answer_target="खोड वनस्पतीला आधार देते आणि पाणी पानांपर्यंत पोहोचवते.",
            ),
        ],
    )


class _FakeGeminiClient:
    def __init__(self, output_model) -> None:
        self._output = output_model
        self.aio = self
        self.models = self

    async def generate_content(self, **_kwargs):
        class _Resp:
            def __init__(self, parsed_obj) -> None:
                self.parsed = parsed_obj
                self.text = parsed_obj.model_dump_json()

        return _Resp(self._output.model_copy(deep=True))


class _FakeBhashiniService(BhashiniService):
    def __init__(self, simulate_timeout: bool = False) -> None:
        cfg = Settings(bhashini_user_id="test_uid", bhashini_ulca_api_key="test_key")
        super().__init__(settings=cfg, max_retries=0)
        self.simulate_timeout = simulate_timeout
        self.call_count = 0

    async def translate_batch(self, texts: List[str], source_lang: str, target_lang: str) -> List[str]:
        self.call_count += 1
        if self.simulate_timeout:
            raise BhashiniTimeoutError("Simulated Bhashini timeout")
        return [f"[{source_lang}->{target_lang}] {t}" for t in texts]


@pytest_asyncio.fixture()
async def api_client(tmp_path: Path):
    db_url = f"sqlite:///{tmp_path / 'test_final_release.db'}"
    test_engine = create_app_engine(db_url)
    Base.metadata.create_all(bind=test_engine)
    TestSession = sessionmaker(bind=test_engine, autocommit=False, autoflush=False, expire_on_commit=False)

    def _override_db():
        db = TestSession()
        try:
            yield db
        finally:
            db.close()

    app.dependency_overrides[get_db] = _override_db
    try:
        transport = httpx.ASGITransport(app=app)
        async with httpx.AsyncClient(transport=transport, base_url="http://testserver") as client:
            yield client
    finally:
        app.dependency_overrides.clear()
        test_engine.dispose()


def test_unicode_language_auto_detection():
    assert detect_language_code("पौधों में प्रकाश संश्लेषण") == "hi"
    assert detect_language_code("वनस्पतींचे भाग कसे तयार आहेत") == "mr"
    assert detect_language_code("தாவரங்களின் பாகங்கள்") == "ta"
    assert detect_language_code("నీటి చక్రం") == "te"
    assert detect_language_code("ᱥᱟᱱᱛᱟᱲᱤ ᱯᱟᱲᱦᱟᱣ") == "sat"
    assert detect_language_code("Water Cycle for Grade 3") == "en"


@pytest.mark.asyncio
async def test_hindi_to_marathi_worksheet_generation(api_client: httpx.AsyncClient):
    sample = _build_sample_worksheet(
        src="hi",
        tgt="mr",
        title_src="पौधों में प्रकाश संश्लेषण",
        title_tgt="वनस्पतींमधील प्रकाशसंश्लेषण",
        summary_src="पौधे धूप, पानी और हवा से अपना भोजन बनाते हैं।",
        summary_tgt="वनस्पती सूर्यप्रकाश, पाणी आणि हवेपासून आपले अन्न तयार करतात.",
    )
    app.dependency_overrides[get_worksheet_service] = lambda: WorksheetService(
        bhashini_service=_FakeBhashiniService(),
        genai_client=_FakeGeminiClient(sample),
    )

    resp = await api_client.post(
        "/generate-worksheet",
        json={
            "user_id": 1,
            "topic_or_text": "पौधों में प्रकाश संश्लेषण",
            "source_language": "hi",
            "target_language": "mr",
            "grade": 3,
            "difficulty": "medium",
            "input_mode": "short_topic",
        },
    )
    assert resp.status_code == 201
    assert "charset=utf-8" in resp.headers["content-type"].lower()
    assert "वनस्पतींमधील प्रकाशसंश्लेषण" in resp.text

    data = resp.json()
    assert data["metadata"]["sheet_id"] >= 1
    assert data["metadata"]["source_language"] == "hi"
    assert data["metadata"]["target_language"] == "mr"
    assert data["metadata"]["generated_mode"] == "online_ai"
    assert len(data["vocabulary_bridge"]) == 4
    assert len(data["mcq_questions"]) == 3
    assert len(data["fill_in_blanks"]) == 3
    assert len(data["match_pairs"]) == 4
    assert len(data["true_false"]) == 2
    assert len(data["short_answers"]) == 2


@pytest.mark.asyncio
async def test_hindi_to_english_auto_detect_worksheet(api_client: httpx.AsyncClient):
    sample = _build_sample_worksheet(
        src="hi",
        tgt="en",
        title_src="जल चक्र",
        title_tgt="The Water Cycle",
        summary_src="सूरज की गर्मी से पानी भाप बनता है और बादल बनकर बरसता है।",
        summary_tgt="The sun heats water into vapor that forms clouds and falls as rain.",
        grade=4,
        difficulty=DifficultyLevel.EASY,
    )
    app.dependency_overrides[get_worksheet_service] = lambda: WorksheetService(
        bhashini_service=_FakeBhashiniService(),
        genai_client=_FakeGeminiClient(sample),
    )

    resp = await api_client.post(
        "/generate-worksheet",
        json={
            "user_id": 2,
            "topic_or_text": "जल चक्र",
            "source_language": "auto",
            "target_language": "en",
            "grade": 4,
            "difficulty": "easy",
        },
    )
    assert resp.status_code == 201
    body = resp.json()
    assert body["metadata"]["source_language"] == "hi"
    assert body["metadata"]["target_language"] == "en"
    assert body["metadata"]["title_target"] == "The Water Cycle"


@pytest.mark.asyncio
async def test_tamil_to_hindi_auto_detect_worksheet(api_client: httpx.AsyncClient):
    sample = _build_sample_worksheet(
        src="ta",
        tgt="hi",
        title_src="நீர் சுழற்சி",
        title_tgt="जल चक्र",
        summary_src="சூரிய வெப்பத்தால் நீர் ஆவியாகி மேகமாக மாறி மழையாகப் பொழிகிறது.",
        summary_tgt="सूरज की गर्मी से पानी भाप बनकर बादल बनता है और बारिश के रूप में गिरता है।",
        grade=3,
    )
    app.dependency_overrides[get_worksheet_service] = lambda: WorksheetService(
        bhashini_service=_FakeBhashiniService(),
        genai_client=_FakeGeminiClient(sample),
    )

    resp = await api_client.post(
        "/generate-worksheet",
        json={
            "user_id": 3,
            "topic_or_text": "நீர் சுழற்சி",
            "source_language": "auto",
            "target_language": "hi",
            "grade": 3,
        },
    )
    assert resp.status_code == 201
    body = resp.json()
    assert body["metadata"]["source_language"] == "ta"
    assert body["metadata"]["target_language"] == "hi"
    assert "நீர் சுழற்சி" in resp.text


@pytest.mark.asyncio
async def test_low_resource_bhashini_enrichment_and_timeout_fallback(api_client: httpx.AsyncClient):
    sample = _build_sample_worksheet(
        src="hi", tgt="sat", title_src="जल चक्र", title_tgt="ᱫᱟᱜ ᱪᱚᱠᱨᱚ",
        summary_src="पानी जीवन है।", summary_tgt="ᱫᱟᱜ ᱫᱚ ᱡᱤᱣᱤ ᱠᱟᱱᱟ᱾",
    )

    # 1. Active Bhashini enrichment for Santali (sat)
    bhashini_ok = _FakeBhashiniService(simulate_timeout=False)
    app.dependency_overrides[get_worksheet_service] = lambda: WorksheetService(
        bhashini_service=bhashini_ok,
        genai_client=_FakeGeminiClient(sample),
    )
    r1 = await api_client.post(
        "/generate-worksheet",
        json={"user_id": 1, "topic_or_text": "जल चक्र", "source_language": "hi", "target_language": "sat", "grade": 2},
    )
    assert r1.status_code == 201
    assert bhashini_ok.call_count == 1
    assert r1.json()["metadata"]["title_target"].startswith("[hi->sat]")

    # 2. Graceful fallback when Bhashini times out
    bhashini_slow = _FakeBhashiniService(simulate_timeout=True)
    app.dependency_overrides[get_worksheet_service] = lambda: WorksheetService(
        bhashini_service=bhashini_slow,
        genai_client=_FakeGeminiClient(sample),
    )
    r2 = await api_client.post(
        "/generate-worksheet",
        json={"user_id": 1, "topic_or_text": "जल चक्र", "source_language": "hi", "target_language": "sat", "grade": 2},
    )
    assert r2.status_code == 201
    assert r2.json()["metadata"]["title_target"] == "ᱫᱟᱜ ᱪᱚᱠᱨᱚ"


@pytest.mark.asyncio
async def test_validation_errors_return_422(api_client: httpx.AsyncClient):
    # Invalid grade
    r1 = await api_client.post(
        "/generate-worksheet",
        json={"user_id": 1, "topic_or_text": "जल चक्र", "source_language": "hi", "target_language": "mr", "grade": 9},
    )
    assert r1.status_code == 422

    # Blank topic
    r2 = await api_client.post(
        "/generate-worksheet",
        json={"user_id": 1, "topic_or_text": "   ", "source_language": "hi", "target_language": "mr", "grade": 3},
    )
    assert r2.status_code == 422

    # Unsupported language code
    r3 = await api_client.post(
        "/generate-worksheet",
        json={"user_id": 1, "topic_or_text": "जल चक्र", "source_language": "hi", "target_language": "zz", "grade": 3},
    )
    assert r3.status_code == 422


@pytest.mark.asyncio
async def test_full_sqlite_crud_worksheets_translations_and_flashcards(api_client: httpx.AsyncClient):
    # 1. Create User
    u_resp = await api_client.post(
        "/users",
        json={"name": "Meera Teacher", "role": "teacher", "mother_tongue": "mr", "preferred_grade": 3},
    )
    assert u_resp.status_code == 201
    uid = u_resp.json()["user_id"]

    # 2. Translate & Persist
    app.dependency_overrides[get_bhashini_service] = lambda: _FakeBhashiniService()
    tr_resp = await api_client.post(
        "/translate",
        json={"user_id": uid, "source_text": "नमस्ते बच्चों", "source_lang": "auto", "target_lang": "mr"},
    )
    assert tr_resp.status_code == 201
    assert tr_resp.json()["source_lang"] == "hi"
    tr_list = await api_client.get(f"/translations/{uid}")
    assert tr_list.status_code == 200 and len(tr_list.json()) == 1

    # 3. Generate Worksheet + Favorite + History Filter + Detail + Delete
    sample = _build_sample_worksheet("hi", "mr", "पौधे", "वनस्पती", "पौधे हरे होते हैं।", "वनस्पती हिरव्या असतात.")
    app.dependency_overrides[get_worksheet_service] = lambda: WorksheetService(
        bhashini_service=_FakeBhashiniService(),
        genai_client=_FakeGeminiClient(sample),
    )
    ws_resp = await api_client.post(
        "/generate-worksheet",
        json={"user_id": uid, "topic_or_text": "पौधे", "source_language": "hi", "target_language": "mr", "grade": 3},
    )
    assert ws_resp.status_code == 201
    sheet_id = ws_resp.json()["metadata"]["sheet_id"]

    fav_resp = await api_client.patch(f"/worksheets/{sheet_id}/favorite", json={"is_favorite": True})
    assert fav_resp.status_code == 200 and fav_resp.json()["is_favorite"] is True

    hist_resp = await api_client.get(f"/worksheets/{uid}?grade=3&target_lang=mr")
    assert hist_resp.status_code == 200
    assert len(hist_resp.json()) == 1 and hist_resp.json()[0]["is_favorite"] is True

    det_resp = await api_client.get(f"/worksheets/detail/{sheet_id}")
    assert det_resp.status_code == 200 and det_resp.json()["metadata"]["sheet_id"] == sheet_id

    # 4. Sync an offline-generated worksheet
    offline_ws = sample.model_copy(deep=True)
    offline_ws.metadata.generated_mode = GeneratedMode.OFFLINE_TEXT_ENGINE
    sync_resp = await api_client.post(
        "/worksheets/sync",
        json={"user_id": uid, "topic": "Offline Passage", "is_favorite": False, "worksheet": offline_ws.model_dump(mode="json")},
    )
    assert sync_resp.status_code == 201
    assert sync_resp.json()["metadata"]["sheet_id"] > sheet_id

    # 5. Delete worksheet -> verify 404
    del_resp = await api_client.delete(f"/worksheets/{sheet_id}")
    assert del_resp.status_code == 200 and del_resp.json()["deleted"] is True
    assert (await api_client.get(f"/worksheets/detail/{sheet_id}")).status_code == 404

    # 6. Generate & Persist Flashcards
    fc_deck = FlashcardDeckOutput(
        cards=[
            GeneratedFlashcardItem(front="जड़", back="मूळ", pronunciation_hint="mool", example_sentence_target="मूळ पाणी शोषते."),
            GeneratedFlashcardItem(front="पत्ती", back="पान", pronunciation_hint="paan", example_sentence_target="पान हिरवे असते."),
            GeneratedFlashcardItem(front="फूल", back="फूल", pronunciation_hint="phool", example_sentence_target="फूल सुंदर आहे."),
        ]
    )
    app.dependency_overrides[get_flashcard_service] = lambda: FlashcardService(genai_client=_FakeGeminiClient(fc_deck))
    fc_resp = await api_client.post(
        "/generate-flashcards",
        json={"user_id": uid, "deck_name": "Plant Words", "topic_or_text": "पौधों के भाग", "source_lang": "auto", "target_lang": "mr", "grade": 3, "card_count": 3},
    )
    assert fc_resp.status_code == 201
    assert len(fc_resp.json()["cards"]) == 3

    fc_list = await api_client.get(f"/flashcards/{uid}?deck_name=Plant%20Words")
    assert fc_list.status_code == 200 and len(fc_list.json()) == 3
