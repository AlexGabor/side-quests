package com.oanatopan.artproject.sumar.feature.announcements

import androidx.compose.runtime.Immutable
import com.oanatopan.artproject.sumar.audio.AudioTrack

/** One recorded announcement on the Anunțuri screen. */
@Immutable
data class Announcement(
    /** Stable and unique: it keys the list and says which one is open. */
    val id: String,
    /** Shown as it is in the item's label, e.g. "2015" or "Femicid". */
    val title: String,
    /** Shown under the player once it's open: one or more paragraphs, separated by `\n`. */
    val text: String,
    val audio: AudioTrack,
)

/**
 * The announcements, in this order (Oana, 2026-12-13), with their recordings (2026-12-14) and
 * texts (Oana, 2026-12-14).
 */
internal val AllAnnouncements: List<Announcement> = listOf(
    Announcement(
        id = "2015",
        title = "2015",
        text = listOf(
            "Un bărbat de 41 de ani a fost condamnat definitiv la 8 luni de închisoare cu " +
                "suspendare pentru abuzarea sexuală a nepoatei sale de 13 ani. Instanța a " +
                "schimbat încadrarea din viol în act sexual cu un minor, motivând că lipsa de " +
                "reacție a copilei și faptul că nu le-a povestit părinților despre abuz " +
                "reprezintă dovezi că aceasta a consimțit la actul sexual;",
        ).joinToString("\n"),
        audio = AudioTrack.Announcement2015,
    ),
    Announcement(
        id = "2020",
        title = "2020",
        text = listOf(
            "Magistrații au analizat cazul unei fete de 13 ani care a fost sechestrată și " +
                "violată în mod repetat, timp de opt luni, de concubinul în vârstă de 32 de " +
                "ani al surorii sale. Judecătoarea a dispus înlocuirea arestului preventiv cu " +
                "arestul la domiciliu. Motivația: faptele inculpatului, „deși reprobabile, nu " +
                "sunt de o gravitate extremă”;",
            "O fată de 11 ani a fost violată de un vecin de 52 de ani. Instanțele din " +
                "România (Judecătoria Oravița și Tribunalul Caraș-Severin) au acceptat " +
                "apărarea agresorului potrivit căreia fetița l-ar fi „provocat” pentru că " +
                "purta haine sumare și au considerat că minora a consimțit. Ulterior, România " +
                "a fost condamnată la Curtea Europeană a Drepturilor Omului (CEDO) pentru că " +
                "nu a protejat victima și nu a analizat lipsa reală de consimțământ raportată " +
                "la vârsta copilului;",
        ).joinToString("\n"),
        audio = AudioTrack.Announcement2020,
    ),
    Announcement(
        id = "2021",
        title = "2021",
        text = listOf(
            "O fată de 13 ani a fost violată de un bărbat de 26 de ani. Parchetul de pe " +
                "lângă judecătoria Panciu a afirmat că inculpatul a acționat în mod spontan. " +
                "Procurorii au decis că infracțiunea a fost comisă la inițiativa persoanei " +
                "vătămate. Bărbatul a fost condamnat la 2 ani și jumătate cu suspendare.",
            "Între 2014 și 2020, aproape jumătate dintre dosarele privind infracțiuni " +
                "sexuale asupra minorilor s-au încheiat cu decizii în care instanțele au " +
                "considerat că victimele nu au fost constrânse fizic sau moral. Magistrații " +
                "invocau frecvent comportamentul victimei, vestimentația, lipsa strigătelor " +
                "de ajutor sau tăcerea ulterioară, ca argumente pentru existența unui " +
                "„consimțământ”",
            "În 2023, legislația din România a fost modificată. Orice act sexual comis de " +
                "un adult cu un minor care nu a împlinit vârsta de 16 ani este încadrat " +
                "automat ca infracțiune de viol săvârșit asupra unui minor (art. 218 din " +
                "Codul Penal).",
            "5 august 2025, în jurul orei 21:30, în orașul Chișineu-Criș, o femeie lucra " +
                "ca ospătar și a fost luată cu forța din fața localului în care lucra ca " +
                "ospătar. Fostul concubin, un bărbat de 35 de ani, a târât-o cu mașina pe o " +
                "distanță raportată de surse între aproximativ 1,5 și 2 km, la o viteză de " +
                "peste 100 km/h, după ce mâinile i-au fi rămas prinse în geam sau de mașină. " +
                "Femeia a fost găsită decedată pe un câmă.",
        ).joinToString("\n"),
        audio = AudioTrack.Announcement2021,
    ),
    Announcement(
        id = "2025",
        title = "2025",
        text = listOf(
            "8 iulie 2025 - Anda Maria Gyurca, o tânără de 23 de ani și mamă a unui " +
                "băiețel a fost omorâtă în comuna Miheșu de Câmpie, județul Mureș. Emil Gânj " +
                "(37 de ani) a pătruns în locuință, a lovit-o mortal cu un topor, apoi a " +
                "incendiat trupul și casa, fugind imediat după faptă. Relația fusese marcată " +
                "de agresiuni fizice, amenințări, răpire și incendieri anterioare (inclusiv " +
                "în februarie 2024 și februarie 2025). Emil Gânj este în continuare căutat de " +
                "autoritățile statului român.",
            "În 2025 au avut loc 66 de femicide.",
            "În 2026, până pe 10 octombrie au fost înregistrate 31 de femicide.",
        ).joinToString("\n"),
        audio = AudioTrack.Announcement2025,
    ),
    Announcement(
        id = "Femicid",
        title = "Femicid",
        text = listOf(
            "Feminicidul este un termen introdus recent în vocabularul politic și juridic " +
                "al violenței împotriva femeilor. Comisia de Statistică a Națiunilor Unite a " +
                "aprobat pe 4 martie 2022 introducerea acestui termen pentru a defini " +
                "„crimele bazate pe gen împotriva femeilor și fetelor”, subliniind nevoia de " +
                "a produce date despre această formă extremă de violență, răspândită peste " +
                "tot în lume, dar insuficient cunoscută și măsurată. La nivel european, " +
                "European Institute for Gender Equality a propus în 2017 următoarea " +
                "definiție: „uciderea unei femei de către partener și moartea unei femei în " +
                "urma unor practici dăunătoare. Prin partener se înțelege partenerul, soțul " +
                "sau fostul partener/soț, indiferent dacă agresorul a locuit sau nu împreună " +
                "cu victima”.",
        ).joinToString("\n"),
        audio = AudioTrack.AnnouncementFemicid,
    ),
)
