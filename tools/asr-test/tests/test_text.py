from asrtest.text import char_score, levenshtein, normalize, strip_opening, word_score


def test_harakat_dan_tanda_waqaf_dibuang():
    assert normalize("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ") == normalize("بسم الله الرحمن الرحيم")


def test_ejaan_utsmani_dan_imlai_dianggap_sama():
    # Keluaran model (Utsmani) vs teks rujukan Tanzil (imla'i).
    assert normalize("السموت") == normalize("السماوات")
    assert normalize("الرحمن") == normalize("الرحمٰن")


def test_variasi_huruf_disatukan():
    assert normalize("رحمة") == normalize("رحمه")
    assert normalize("هدى") == normalize("هدي")
    assert normalize("يؤمنون") == normalize("يومنون")


def test_levenshtein():
    assert levenshtein("kitten", "sitting") == 3
    assert levenshtein(["a", "b"], ["a", "b"]) == 0
    assert levenshtein("", "abc") == 3


def test_skor_identik_satu():
    ref = normalize("قل هو الله أحد")
    assert char_score(ref, ref) == 1.0
    assert word_score(ref, ref) == 1.0


def test_skor_tidak_negatif():
    assert char_score("ابتثجحخدذرزسشصضطظعغفقكلمنهوي" * 3, "قل") == 0.0


def test_bacaan_setengah_skornya_rendah():
    ref = normalize("الحمد لله رب العالمين")
    half = normalize("الحمد لله")
    assert char_score(half, ref) < 0.6


def test_basmalah_di_awal_dibuang_bila_ayat_tidak_diawali_basmalah():
    ref = normalize("تبارك الذي بيده الملك وهو على كل شيء قدير")
    hyp = normalize("بسم الله الرحمن الرحيم تبارك الذي بيده الملك وهو على كل شيء قدير")
    assert strip_opening(hyp, ref) == ref


def test_basmalah_dipertahankan_bila_ayatnya_memang_basmalah():
    ref = normalize("بسم الله الرحمن الرحيم")
    assert strip_opening(ref, ref) == ref
