package com.bipsasolar.customer.model

import androidx.annotation.DrawableRes
import com.bipsasolar.customer.R
import kotlin.math.pow

enum class GalleryCategoryId(
    val titleEn: String,
    val titleOr: String,
    val shortBadge: String,
    val summaryOr: String,
    @DrawableRes val coverResId: Int
) {
    PM_SURYA_GHAR(
        titleEn = "PM Surya Ghar: Muft Bijli Yojana",
        titleOr = "ପିଏମ୍ ସୂର୍ଯ୍ୟ ଘର: ମୁଫ୍ତ ବିଜୁଳି ଯୋଜନା",
        shortBadge = "GOVT SCHEME",
        summaryOr = "ଯୋଜନା ପରିଚୟ, ଯୋଗ୍ୟତା, ପଞ୍ଜୀକରଣ, ସବ୍‌ସିଡି ପ୍ରକ୍ରିୟା ଓ ଅଫିସିଆଲ୍ ପୋର୍ଟାଲ୍ ସୂଚନା।",
        coverResId = R.drawable.img_gallery_pm_surya_ghar_1796837773245
    ),
    INSTALLATION_GUIDE(
        titleEn = "Complete Solar Installation Guide",
        titleOr = "ସମ୍ପୂର୍ଣ୍ଣ ସୋଲାର୍ ସଂସ୍ଥାପନ ମାର୍ଗଦର୍ଶିକା",
        shortBadge = "10 STEPS",
        summaryOr = "ଅନୁସନ୍ଧାନ ଠାରୁ ଆରମ୍ଭ କରି ଷ୍ଟ୍ରକ୍ଚର୍, ପ୍ୟାନେଲ୍, ଇନଭର୍ଟର୍, ନେଟ୍ ମିଟର୍ ଓ କମିଶନିଂ ପର୍ଯ୍ୟନ୍ତ ୧୦ଟି ପର୍ଯ୍ୟାୟ।",
        coverResId = R.drawable.img_gallery_solar_structure_1796837775336
    ),
    SOLAR_LOAN(
        titleEn = "Solar Loan & EMI Guide",
        titleOr = "ସୋଲାର୍ ଋଣ ଓ ଇଏମ୍‌ଆଇ ମାର୍ଗଦର୍ଶିକା",
        shortBadge = "FINANCING",
        summaryOr = "ବ୍ୟାଙ୍କ୍ ଋଣ ପ୍ରକ୍ରିୟା, ଆବଶ୍ୟକ କାଗଜପତ୍ର, ଯୋଗ୍ୟତା ଯାଞ୍ଚ ଓ ଇଏମ୍‌ଆଇ ଗଣନା ବୁଝନ୍ତୁ।",
        coverResId = R.drawable.img_gallery_solar_loan_1796837777294
    ),
    ELECTRICAL_DIAGRAMS(
        titleEn = "Solar Electrical Diagrams",
        titleOr = "ସୋଲାର୍ ବିଦ୍ୟୁତ୍ ସଂଯୋଗ ଚିତ୍ର",
        shortBadge = "DIAGRAMS",
        summaryOr = "ଅନ୍-ଗ୍ରିଡ୍, ଅଫ୍-ଗ୍ରିଡ୍ ଓ ହାଇବ୍ରିଡ୍ ସୋଲାର୍ ସିଷ୍ଟମର ଶିକ୍ଷାମୂଳକ ବ୍ଲକ୍ ଡାୟାଗ୍ରାମ୍ (ଓଡ଼ିଆ ଓ ଇଂରାଜୀ)।",
        coverResId = R.drawable.img_gallery_inverter_netmeter_1796837775451
    ),
    AGRI_FENCE(
        titleEn = "Jhatka Machine / Agri Electric Fence",
        titleOr = "ଝଟକା ମେସିନ୍ / କୃଷି ଇଲେକ୍ଟ୍ରିକ୍ ଫେନ୍ସ",
        shortBadge = "AGRI SAFETY",
        summaryOr = "ସାର୍ଟିଫାଏଡ୍ ସୋଲାର୍ ଫେନ୍ସ ଏନର୍ଜାଇଜର୍, ଇନସୁଲେଟର୍, ଆର୍ଥିଂ ଓ ନିରାପଦ କୃଷି ସୁରକ୍ଷା।",
        coverResId = R.drawable.img_gallery_agri_fence_1796837779206
    );

    companion object {
        fun fromRaw(raw: String?): GalleryCategoryId =
            entries.firstOrNull { it.name == raw } ?: PM_SURYA_GHAR
    }
}

data class GalleryPhotoItem(
    val id: String,
    val category: GalleryCategoryId,
    @DrawableRes val imageResId: Int,
    val titleEn: String,
    val titleOr: String,
    val explanationOr: String,
    val caption: String
)

data class GalleryEducationalStep(
    val stepNumber: Int,
    val titleEn: String,
    val titleOr: String,
    val descriptionOr: String,
    val keyPointEn: String,
    @DrawableRes val imageResId: Int
)

data class GalleryInfoSection(
    val titleEn: String,
    val titleOr: String,
    val bodyOr: String,
    val bulletsOr: List<String> = emptyList()
)

enum class SolarDiagramType(
    val titleEn: String,
    val titleOr: String,
    val summaryOr: String
) {
    ON_GRID(
        titleEn = "On-Grid Solar System",
        titleOr = "ଅନ୍-ଗ୍ରିଡ୍ ସୋଲାର୍ ସିଷ୍ଟମ୍",
        summaryOr = "ସୋଲାର୍ ପ୍ୟାନେଲ୍ → DC ସୁରକ୍ଷା → ଗ୍ରିଡ୍-ଟାଇଡ୍ ଇନଭର୍ଟର୍ → AC ବିତରଣ ବୋର୍ଡ → ବାଇ-ଡିରେକ୍ସନାଲ୍ ନେଟ୍ ମିଟର୍ → ବିଦ୍ୟୁତ୍ ଗ୍ରିଡ୍।"
    ),
    OFF_GRID(
        titleEn = "Off-Grid Solar System",
        titleOr = "ଅଫ୍-ଗ୍ରିଡ୍ ସୋଲାର୍ ସିଷ୍ଟମ୍",
        summaryOr = "ସୋଲାର୍ ପ୍ୟାନେଲ୍ → ଚାର୍ଜ କଣ୍ଟ୍ରୋଲର୍ / ହାଇବ୍ରିଡ୍ ଇନଭର୍ଟର୍ → ବ୍ୟାଟେରୀ ବ୍ୟାଙ୍କ୍ → ସୁରକ୍ଷିତ AC ବୋର୍ଡ → ଘରୋଇ ଲୋଡ୍।"
    ),
    HYBRID(
        titleEn = "Hybrid Solar System",
        titleOr = "ହାଇବ୍ରିଡ୍ ସୋଲାର୍ ସିଷ୍ଟମ୍",
        summaryOr = "ସୋଲାର୍ ପ୍ୟାନେଲ୍ → ହାଇବ୍ରିଡ୍ ଇନଭର୍ଟର୍ ↔ ବ୍ୟାଟେରୀ ବ୍ୟାଙ୍କ୍ → ଘରୋଇ ଲୋଡ୍ ଏବଂ ଉପଯୁକ୍ତ ସୁରକ୍ଷା ସହିତ ବିଦ୍ୟୁତ୍ ଗ୍ରିଡ୍ ସଂଯୋଗ।"
    )
}

data class DiagramComponentInfo(
    val nameEn: String,
    val nameOr: String,
    val roleOr: String
)

data class EmiCalculationResult(
    val monthlyEmi: Double,
    val totalPayment: Double,
    val totalInterest: Double
)

object SolarGalleryCatalog {

    const val PM_SURYA_GHAR_CONSUMER_URL = "https://consumer.pmsuryaghar.gov.in/consumer/#/login"
    const val PM_SURYA_GHAR_DISCLAIMER_OR =
        "ଗୁରୁତ୍ୱପୂର୍ଣ୍ଣ ସୂଚନା: ସବ୍‌ସିଡି ଯୋଗ୍ୟତା, ସବ୍‌ସିଡି ପରିମାଣ ଏବଂ ଚୂଡ଼ାନ୍ତ ଅନୁମୋଦନ ବର୍ତ୍ତମାନର ଅଫିସିଆଲ୍ ସରକାରୀ ନିୟମ (MNRE / DISCOM) ଉପରେ ସମ୍ପୂର୍ଣ୍ଣ ନିର୍ଭର କରେ। କୌଣସି ନିଶ୍ଚିତ ସବ୍‌ସିଡି କିମ୍ବା ଅନୁମୋଦନର ପ୍ରତିଶ୍ରୁତି ଦିଆଯାଉନାହିଁ।"

    const val LOAN_DISCLAIMER_OR =
        "ସ୍ପଷ୍ଟ ସୂଚନା: ସରକାରୀ ଯୋଜନାର ଲାଭ, ବ୍ୟାଙ୍କ୍ ସୋଲାର୍ ଋଣ ଏବଂ ବ୍ୟକ୍ତିଗତ ଋଣଦାତା ଅଫର୍ ଭିନ୍ନ ଅଟେ। ସୁଧ ହାର, ଋଣ ସୀମା, ଯୋଗ୍ୟତା ଓ ଅନୁମୋଦନ କେବଳ ସମ୍ପୃକ୍ତ ବ୍ୟାଙ୍କ୍ କିମ୍ବା ଋଣଦାତାଙ୍କ ବର୍ତ୍ତମାନର ଯାଞ୍ଚ ହୋଇଥିବା ସର୍ତ୍ତାବଳୀ ଉପରେ ନିର୍ଭର କରେ। ଏଠାରେ କୌଣସି କଳ୍ପିତ ସୁଧ ହାର କିମ୍ବା ନିଶ୍ଚିତ ଋଣ ଅନୁମୋଦନ ଦର୍ଶାଯାଇନାହିଁ।"

    const val ELECTRICAL_SAFETY_NOTICE_OR =
        "ସୁରକ୍ଷା ସତର୍କତା: ଏହି ଚିତ୍ରଗୁଡ଼ିକ କେବଳ ଶିକ୍ଷାମୂଳକ ଧାରଣା ପାଇଁ, ଏହା ନିଜେ ତାର ଯୋଡ଼ିବା (DIY wiring) ନିର୍ଦ୍ଦେଶ ନୁହେଁ। ଜୀବନ୍ତ ବିଦ୍ୟୁତ୍ ସଂଯୋଗ ବିପଦଜନକ ହୋଇପାରେ। ପ୍ରଯୁଜ୍ୟ ବିଦ୍ୟୁତ୍ ମାନଦଣ୍ଡ ଅନୁସାରେ କେବଳ ଯୋଗ୍ୟ ଓ ପ୍ରଶିକ୍ଷିତ ସୋଲାର୍ ଇଲେକ୍ଟ୍ରିସିଆନ୍‌ଙ୍କ ଦ୍ୱାରା ସଂସ୍ଥାପନ ଓ କମିଶନିଂ କରାନ୍ତୁ।"

    const val AGRI_FENCE_SAFETY_NOTICE_OR =
        "ନିରାପତ୍ତା ଓ ଆଇନଗତ ସତର୍କତା: କେବଳ ସାର୍ଟିଫାଏଡ୍ ଓ ବ୍ୟବସାୟିକ ଭାବେ ନିର୍ମିତ କୃଷି ଫେନ୍ସ ଏନର୍ଜାଇଜର୍ ବ୍ୟବହାର କରନ୍ତୁ। କେବେବି ଘରୋଇ AC ମେନ୍ସ ବିଦ୍ୟୁତ୍ ସହିତ ସିଧାସଳଖ ସଂଯୋଗ କିମ୍ବା ଘରେ ତିଆରି ଝଟକା ସର୍କିଟ୍ ବ୍ୟବହାର କରନ୍ତୁ ନାହିଁ—ଏହା ପ୍ରାଣଘାତକ ଓ ବେଆଇନ ଅଟେ। ପ୍ରଯୁଜ୍ୟ ବିଦ୍ୟୁତ୍ ଓ ବନ୍ୟପ୍ରାଣୀ ସୁରକ୍ଷା ନିୟମ ଅନୁସାରେ ଯୋଗ୍ୟ ଇନ୍‌ଷ୍ଟଲର୍‌ଙ୍କ ଦ୍ୱାରା ସ୍ଥାପନ କରାନ୍ତୁ।"

    val pmSuryaGharSections: List<GalleryInfoSection> = listOf(
        GalleryInfoSection(
            titleEn = "Scheme Introduction & Objectives",
            titleOr = "ଯୋଜନା ପରିଚୟ ଓ ଉଦ୍ଦେଶ୍ୟ",
            bodyOr = "ପିଏମ୍ ସୂର୍ଯ୍ୟ ଘର: ମୁଫ୍ତ ବିଜୁଳି ଯୋଜନା ହେଉଛି ଭାରତ ସରକାରଙ୍କର ଏକ ଆବାସିକ ରୁଫ୍‌ଟପ୍ ସୋଲାର୍ ପ୍ରୋତ୍ସାହନ ଯୋଜନା। ଏହାର ମୁଖ୍ୟ ଲକ୍ଷ୍ୟ ହେଉଛି ଘରର ଛାତରେ ସୌରଶକ୍ତି ପ୍ୟାନେଲ୍ ବସାଇ ସ୍ୱଚ୍ଛ ବିଦ୍ୟୁତ୍ ଉତ୍ପାଦନ ବଢ଼ାଇବା ଏବଂ ପରିବାରର ମାସିକ ବିଦ୍ୟୁତ୍ ଖର୍ଚ୍ଚ କମାଇବା।",
            bulletsOr = listOf(
                "ଆବାସିକ ଘରଗୁଡ଼ିକରେ ଅନ୍-ଗ୍ରିଡ୍ ରୁଫ୍‌ଟପ୍ ସୋଲାର୍ ବ୍ୟବସ୍ଥାକୁ ପ୍ରୋତ୍ସାହନ।",
                "ଅତିରିକ୍ତ ଉତ୍ପାଦିତ ସୌର ବିଦ୍ୟୁତ୍ ନେଟ୍ ମିଟର୍ ମାଧ୍ୟମରେ ଗ୍ରିଡ୍‌କୁ ପଠାଇବା।",
                "ପରିବେଶ-ଅନୁକୂଳ ସ୍ୱଚ୍ଛ ଶକ୍ତି ଓ ଦୀର୍ଘକାଳୀନ ଶକ୍ତି ସ୍ୱାବଲମ୍ବୀତା।"
            )
        ),
        GalleryInfoSection(
            titleEn = "Eligibility & Required Documents",
            titleOr = "ଯୋଗ୍ୟତା ଓ ଆବଶ୍ୟକ ଦସ୍ତାବିଜ୍",
            bodyOr = "ଆବେଦନକାରୀ ଭାରତୀୟ ନାଗରିକ ହୋଇଥିବା ଏବଂ ନିଜର ଉପଯୁକ୍ତ ଛାତ ଥିବା ଆବାସିକ ବିଦ୍ୟୁତ୍ ସଂଯୋଗ (Domestic Electricity Connection) ଥିବା ଆବଶ୍ୟକ।",
            bulletsOr = listOf(
                "ଆଧାର କାର୍ଡ (ସମ୍ମୁଖ ଓ ପଛ ଭାଗ) ଏବଂ ପ୍ୟାନ୍ କାର୍ଡ।",
                "ସାମ୍ପ୍ରତିକ ଘରୋଇ ବିଦ୍ୟୁତ୍ ବିଲ୍ (Consumer Number ସ୍ପଷ୍ଟ ଥିବା ଆବଶ୍ୟକ)।",
                "ବ୍ୟାଙ୍କ୍ ପାସ୍‌ବୁକ୍ କିମ୍ବା କ୍ୟାନ୍ସେଲ୍‌ଡ ଚେକ୍ (ଆକାଉଣ୍ଟ୍ ଓ IFSC ପାଇଁ)।",
                "ଆବେଦନକାରୀଙ୍କ ମୋବାଇଲ୍ ନମ୍ବର୍ ଓ ଇମେଲ୍ ଆଇଡି।"
            )
        ),
        GalleryInfoSection(
            titleEn = "Step-by-Step Consumer Registration",
            titleOr = "ପର୍ଯ୍ୟାୟକ୍ରମେ ଉପଭୋକ୍ତା ପଞ୍ଜୀକରଣ ପ୍ରକ୍ରିୟା",
            bodyOr = "ଉପଭୋକ୍ତା ନିଜେ ଅଫିସିଆଲ୍ ପିଏମ୍ ସୂର୍ଯ୍ୟ ଘର ପୋର୍ଟାଲ୍‌ରେ ପଞ୍ଜୀକରଣ କରି ଆବେଦନ ଟ୍ରାକ୍ କରିପାରିବେ।",
            bulletsOr = listOf(
                "୧. ଅଫିସିଆଲ୍ ପୋର୍ଟାଲ୍ (consumer.pmsuryaghar.gov.in) ଖୋଲନ୍ତୁ।",
                "୨. ରାଜ୍ୟ (Odisha), DISCOM (ଯଥା TPCODL) ଏବଂ Consumer Number ଚୟନ କରନ୍ତୁ।",
                "୩. ମୋବାଇଲ୍ OTP ଓ ଇମେଲ୍ ମାଧ୍ୟମରେ ଲଗଇନ୍ ସମ୍ପୂର୍ଣ୍ଣ କରନ୍ତୁ।",
                "୪. ରୁଫ୍‌ଟପ୍ ସୋଲାର୍ ପାଇଁ ଆବେଦନ ଦାଖଲ କରି ଟେକ୍ନିକାଲ୍ ଫିଜିବିଲିଟି ଅନୁମୋଦନ ଅପେକ୍ଷା କରନ୍ତୁ।"
            )
        ),
        GalleryInfoSection(
            titleEn = "Rooftop Installation, Subsidy & Inspection",
            titleOr = "ସଂସ୍ଥାପନ, ଯାଞ୍ଚ ଓ ସବ୍‌ସିଡି ଆବେଦନ ପ୍ରକ୍ରିୟା",
            bodyOr = "DISCOM ଠାରୁ ଫିଜିବିଲିଟି ଅନୁମୋଦନ ମିଳିବା ପରେ ପଞ୍ଜୀକୃତ ଭେଣ୍ଡର୍‌ଙ୍କ ଦ୍ୱାରା ମାନକ ସୋଲାର୍ ପ୍ଲାଣ୍ଟ୍ ବସାଯାଏ।",
            bulletsOr = listOf(
                "ପଞ୍ଜୀକୃତ ଭେଣ୍ଡର୍‌ଙ୍କ ଦ୍ୱାରା ଷ୍ଟ୍ରକ୍ଚର୍, ପ୍ୟାନେଲ୍, ଇନଭର୍ଟର୍ ଓ ସୁରକ୍ଷା ବକ୍ସ ସଂସ୍ଥାପନ।",
                "ପ୍ଲାଣ୍ଟ୍ ବିବରଣୀ ଓ ଫଟୋ ଅଫିସିଆଲ୍ ପୋର୍ଟାଲ୍‌ରେ ଅପଲୋଡ୍ ଏବଂ ନେଟ୍ ମିଟର୍ ଆବେଦନ।",
                "DISCOM ଅଧିକାରୀଙ୍କ ଦ୍ୱାରା ସ୍ଥଳ ଯାଞ୍ଚ (Inspection) ଓ କମିଶନିଂ ସାର୍ଟିଫିକେଟ୍ ଜାରି।",
                "କମିଶନିଂ ପରେ ପୋର୍ଟାଲ୍‌ରେ ବ୍ୟାଙ୍କ୍ ବିବରଣୀ ଦାଖଲ; ସରକାରୀ ନିୟମ ଓ ଯାଞ୍ଚ ଅନୁସାରେ ସବ୍‌ସିଡି ପ୍ରକ୍ରିୟା ଆଗକୁ ବଢ଼େ।"
            )
        ),
        GalleryInfoSection(
            titleEn = "Net Meter & Commissioning Explained",
            titleOr = "ନେଟ୍ ମିଟର୍ ଓ କମିଶନିଂ ବୁଝନ୍ତୁ",
            bodyOr = "ବାଇ-ଡିରେକ୍ସନାଲ୍ ନେଟ୍ ମିଟର୍ ଆପଣଙ୍କ ଘର ବ୍ୟବହାର କରିଥିବା ଗ୍ରିଡ୍ ବିଦ୍ୟୁତ୍ (Import) ଏବଂ ସୋଲାର୍ ପ୍ଲାଣ୍ଟ୍‌ରୁ ଗ୍ରିଡ୍‌କୁ ଯାଇଥିବା ଅତିରିକ୍ତ ବିଦ୍ୟୁତ୍ (Export) ଉଭୟକୁ ମାପିଥାଏ। କମିଶନିଂ ସମୟରେ ସୁରକ୍ଷା, ଆର୍ଥିଂ ଓ ଗ୍ରିଡ୍ ସିଙ୍କ୍ରୋନାଇଜେସନ୍ ପରୀକ୍ଷା କରାଯାଏ।"
        )
    )

    val installationSteps: List<GalleryEducationalStep> = listOf(
        GalleryEducationalStep(
            stepNumber = 1,
            titleEn = "Customer Enquiry & Application",
            titleOr = "ଗ୍ରାହକ ଅନୁସନ୍ଧାନ ଓ ଆବେଦନ",
            descriptionOr = "ଆପଣଙ୍କ ଘରୋଇ କିମ୍ବା କୃଷି ବିଦ୍ୟୁତ୍ ଆବଶ୍ୟକତା ଅନୁସାରେ ସୋଲାର୍ ପରାମର୍ଶ ନିଅନ୍ତୁ ଏବଂ BIPSA SOLAR ଆପ୍ କିମ୍ବା ଅଫିସିଆଲ୍ ପୋର୍ଟାଲ୍‌ରେ ଆବେଦନ ଆରମ୍ଭ କରନ୍ତୁ।",
            keyPointEn = "Define load requirement & submit KYC details",
            imageResId = R.drawable.img_gallery_pm_surya_ghar_1796837773245
        ),
        GalleryEducationalStep(
            stepNumber = 2,
            titleEn = "Electricity Bill & Site Inspection",
            titleOr = "ବିଦ୍ୟୁତ୍ ବିଲ୍ ଯାଞ୍ଚ ଓ ସ୍ଥଳ ପରିଦର୍ଶନ",
            descriptionOr = "ସାମ୍ପ୍ରତିକ ବିଦ୍ୟୁତ୍ ବିଲ୍‌ର Sanctioned Load, ମାସିକ ୟୁନିଟ୍ ବ୍ୟବହାର ଏବଂ ଘରର ବିଦ୍ୟୁତ୍ ପ୍ୟାନେଲ୍ ସ୍ଥିତି ଟେକ୍ନିକାଲ୍ ଟିମ୍ ଦ୍ୱାରା ଯାଞ୍ଚ କରାଯାଏ।",
            keyPointEn = "Verify consumer number, sanctioned load & billing phase",
            imageResId = R.drawable.img_solar_hero_1796830117474
        ),
        GalleryEducationalStep(
            stepNumber = 3,
            titleEn = "Roof Measurement & Shadow Analysis",
            titleOr = "ଛାତ ମାପ ଓ ଛାୟା ବିଶ୍ଳେଷଣ",
            descriptionOr = "ଛାତର ମୋଟ ଖୋଲା କ୍ଷେତ୍ରଫଳ, ଦିଗ (ସାଧାରଣତଃ ଦକ୍ଷିଣମୁଖୀ) ଏବଂ ଗଛ କିମ୍ବା ପାଖ କୋଠାର ଛାୟା ପଡ଼ିବା ସମୟ ମାପ କରି ସର୍ବୋତ୍ତମ ଲେଆଉଟ୍ ପ୍ରସ୍ତୁତ କରାଯାଏ।",
            keyPointEn = "Shadow-free south-facing layout maximizes solar output",
            imageResId = R.drawable.solar_farm_golden_sunrise_1796831886630
        ),
        GalleryEducationalStep(
            stepNumber = 4,
            titleEn = "Solar Structure Installation",
            titleOr = "ସୋଲାର୍ ଷ୍ଟ୍ରକ୍ଚର୍ ସ୍ଥାପନ",
            descriptionOr = "ଖରା, ବର୍ଷା ଓ ଝଡ଼ ପବନ ସହିପାରିବା ଭଳି ଗାଲଭାନାଇଜ୍‌ଡ୍ (GI/HDGI) ଷ୍ଟ୍ରକ୍ଚର୍ ଛାତରେ ସଠିକ୍ କୋଣ (Tilt Angle) ଓ ୱାଟର୍‌ପ୍ରୁଫିଂ ସହିତ ମଜବୁତ୍ ଭାବେ ବସାଯାଏ।",
            keyPointEn = "Wind-rated corrosion-resistant mounting with roof waterproofing",
            imageResId = R.drawable.img_gallery_solar_structure_1796837775336
        ),
        GalleryEducationalStep(
            stepNumber = 5,
            titleEn = "Solar Panel Mounting",
            titleOr = "ସୋଲାର୍ ପ୍ୟାନେଲ୍ ସଂସ୍ଥାପନ",
            descriptionOr = "ଉଚ୍ଚ-କ୍ଷମତା ସମ୍ପନ୍ନ ସୋଲାର୍ PV ମଡ୍ୟୁଲ୍‌ଗୁଡ଼ିକୁ ସୁରକ୍ଷିତ କ୍ଲାମ୍ପ୍ ଓ ଷ୍ଟେନଲେସ୍ ଷ୍ଟିଲ୍ ବୋଲ୍ଟ ଦ୍ୱାରା ଷ୍ଟ୍ରକ୍ଚର୍ ଉପରେ ସଠିକ୍ ଦୂରତା ରଖି ଲଗାଯାଏ।",
            keyPointEn = "Secure module clamping with ventilation airflow underneath",
            imageResId = R.drawable.img_solar_installation_1796830118626
        ),
        GalleryEducationalStep(
            stepNumber = 6,
            titleEn = "DC Cable & Protection Equipment",
            titleOr = "DC କେବୁଲ୍ ଓ ସୁରକ୍ଷା ଉପକରଣ (DCDB)",
            descriptionOr = "UV-ପ୍ରତିରୋଧୀ ସୋଲାର୍ DC କେବୁଲ୍, MC4 କନେକ୍ଟର୍, DC ଫ୍ୟୁଜ୍ ଓ ସର୍ଜ୍ ପ୍ରୋଟେକ୍ସନ୍ ଡିଭାଇସ୍ (DCDB/SPD) ଯୋଗ୍ୟ ଟେକ୍ନିସିଆନ୍‌ଙ୍କ ଦ୍ୱାରା ସଂଯୁକ୍ତ କରାଯାଏ।",
            keyPointEn = "Weatherproof DC cabling with surge & over-current protection",
            imageResId = R.drawable.img_gallery_inverter_netmeter_1796837775451
        ),
        GalleryEducationalStep(
            stepNumber = 7,
            titleEn = "Inverter Installation",
            titleOr = "ଇନଭର୍ଟର୍ ସଂସ୍ଥାପନ",
            descriptionOr = "ଛାଇଯୁକ୍ତ ଓ ପବନ ଚଳାଚଳ ଥିବା କାନ୍ଥରେ ସୋଲାର୍ ଇନଭର୍ଟର୍ ଲଗାଯାଏ, ଯାହା ପ୍ୟାନେଲ୍‌ରୁ ଆସୁଥିବା DC ଶକ୍ତିକୁ ଘରୋଇ ଉପଯୋଗୀ AC ବିଦ୍ୟୁତ୍‌ରେ ପରିଣତ କରେ।",
            keyPointEn = "Shaded, ventilated wall mounting for optimal inverter life",
            imageResId = R.drawable.img_gallery_inverter_netmeter_1796837775451
        ),
        GalleryEducationalStep(
            stepNumber = 8,
            titleEn = "AC Distribution Board Connection",
            titleOr = "AC ବିତରଣ ବୋର୍ଡ ସଂଯୋଗ (ACDB)",
            descriptionOr = "ଇନଭର୍ଟର୍ ଆଉଟ୍‌ପୁଟ୍‌କୁ AC ସୁରକ୍ଷା ବକ୍ସ (MCB/RCCB/SPD) ଓ ଆର୍ଥିଂ ବ୍ୟବସ୍ଥା ସହିତ ଘରର ମେନ୍ ବିତରଣ ବୋର୍ଡରେ ଯୋଗ୍ୟ ଇଲେକ୍ଟ୍ରିସିଆନ୍‌ଙ୍କ ଦ୍ୱାରା ଯୋଡ଼ାଯାଏ।",
            keyPointEn = "Dedicated ACDB protection and certified earthing pits",
            imageResId = R.drawable.img_gallery_inverter_netmeter_1796837775451
        ),
        GalleryEducationalStep(
            stepNumber = 9,
            titleEn = "Net Meter Installation",
            titleOr = "ନେଟ୍ ମିଟର୍ ସ୍ଥାପନ",
            descriptionOr = "DISCOM ଅନୁମୋଦନ ଓ ଯାଞ୍ଚ ପରେ ପୁରୁଣା ମିଟର୍ ବଦଳରେ ବାଇ-ଡିରେକ୍ସନାଲ୍ ନେଟ୍ ମିଟର୍ ବସାଯାଏ, ଯାହା ବିଦ୍ୟୁତ୍ ଆମଦାନୀ ଓ ରପ୍ତାନୀ ହିସାବ ରଖେ।",
            keyPointEn = "DISCOM-verified bidirectional import/export metering",
            imageResId = R.drawable.img_gallery_pm_surya_ghar_1796837773245
        ),
        GalleryEducationalStep(
            stepNumber = 10,
            titleEn = "Testing, Commissioning & Handover",
            titleOr = "ପରୀକ୍ଷଣ, କମିଶନିଂ ଓ ହସ୍ତାନ୍ତର",
            descriptionOr = "ଭୋଲ୍ଟେଜ୍, ଆର୍ଥିଂ, ଆଣ୍ଟି-ଆଇଲ୍ୟାଣ୍ଡିଂ ସୁରକ୍ଷା ଓ ଉତ୍ପାଦନ ଯାଞ୍ଚ କରିବା ପରେ ୱାରେଣ୍ଟି କାଗଜପତ୍ର, ସଫାଇ ନିର୍ଦ୍ଦେଶାବଳୀ ଓ ମନିଟରିଂ ସୂଚନା ଗ୍ରାହକଙ୍କୁ ହସ୍ତାନ୍ତର କରାଯାଏ।",
            keyPointEn = "Full safety verification, warranty handover & maintenance brief",
            imageResId = R.drawable.img_solar_installation_1796830118626
        )
    )

    val loanGuideSteps: List<GalleryInfoSection> = listOf(
        GalleryInfoSection(
            titleEn = "1. Financing Options & Clear Distinction",
            titleOr = "୧. ଉପଲବ୍ଧ ଅର୍ଥବ୍ୟବସ୍ଥା ବିକଳ୍ପ ଓ ସ୍ପଷ୍ଟ ପାର୍ଥକ୍ୟ",
            bodyOr = "ସୋଲାର୍ ପ୍ଲାଣ୍ଟ୍ ପାଇଁ ଗ୍ରାହକ ନିଜ ସଞ୍ଚୟ, ରାଷ୍ଟ୍ରାୟତ୍ତ/ବେସରକାରୀ ବ୍ୟାଙ୍କ୍ ସୋଲାର୍ ଋଣ କିମ୍ବା ଅଂଶଗ୍ରହଣକାରୀ NBFC/ଋଣଦାତା ବିକଳ୍ପ ବିଚାର କରିପାରିବେ।",
            bulletsOr = listOf(
                "ସରକାରୀ ଯୋଜନା ଲାଭ: କେବଳ ଅଫିସିଆଲ୍ ସରକାରୀ ପୋର୍ଟାଲ୍ ଓ ନିୟମ ଅନୁସାରେ ପ୍ରଯୁଜ୍ୟ।",
                "ବ୍ୟାଙ୍କ୍ ସୋଲାର୍ ଋଣ: ବ୍ୟାଙ୍କ୍‌ର ନିଜସ୍ୱ ଯୋଗ୍ୟତା, ଡକ୍ୟୁମେଣ୍ଟ୍ ଓ ବର୍ତ୍ତମାନର ସୁଧ ନୀତି ଅନୁସାରେ।",
                "ବ୍ୟକ୍ତିଗତ ଋଣଦାତା ଅଫର୍: ପ୍ରତ୍ୟେକ ଋଣଦାତାଙ୍କ ସର୍ତ୍ତାବଳୀ, ପ୍ରୋସେସିଂ ଫି ଓ ଅବଧି ଭିନ୍ନ ହୋଇଥାଏ।"
            )
        ),
        GalleryInfoSection(
            titleEn = "2. Bank or Participating Lender Enquiry",
            titleOr = "୨. ବ୍ୟାଙ୍କ୍ କିମ୍ବା ଋଣଦାତା ଅନୁସନ୍ଧାନ",
            bodyOr = "ଆପଣଙ୍କ ନିକଟସ୍ଥ ବ୍ୟାଙ୍କ୍ ଶାଖା କିମ୍ବା ଅଫିସିଆଲ୍ ବ୍ୟାଙ୍କ୍ ପୋର୍ଟାଲ୍‌ରେ ଯୋଗାଯୋଗ କରି ବର୍ତ୍ତମାନର ଯାଞ୍ଚ ହୋଇଥିବା ସୋଲାର୍ ଋଣ ସର୍ତ୍ତାବଳୀ, ମାର୍ଜିନ୍ ଅର୍ଥ ଓ ପରିଶୋଧ ଅବଧି ବୁଝନ୍ତୁ।"
        ),
        GalleryInfoSection(
            titleEn = "3. Loan Eligibility Checks",
            titleOr = "୩. ଋଣ ଯୋଗ୍ୟତା ଯାଞ୍ଚ",
            bodyOr = "ବ୍ୟାଙ୍କ୍ ସାଧାରଣତଃ ଆବେଦନକାରୀଙ୍କ ବୟସ, ଆୟର ଉତ୍ସ, କ୍ରେଡିଟ୍ ଇତିହାସ, ଘର ମାଲିକାନା ଏବଂ ବିଦ୍ୟୁତ୍ ବିଲ୍ ନିୟମିତତା ଯାଞ୍ଚ କରିଥାଏ। ଯୋଗ୍ୟତା ପ୍ରତ୍ୟେକ ବ୍ୟାଙ୍କ୍‌ରେ ଭିନ୍ନ ହୋଇପାରେ।"
        ),
        GalleryInfoSection(
            titleEn = "4. Required KYC & Electricity Documents",
            titleOr = "୪. ଆବଶ୍ୟକ KYC ଓ ବିଦ୍ୟୁତ୍ ଦସ୍ତାବିଜ୍",
            bodyOr = "ବ୍ୟାଙ୍କ୍ ଯାଞ୍ଚ ପାଇଁ ସାଧାରଣତଃ ନିମ୍ନଲିଖିତ କାଗଜପତ୍ର ଆବଶ୍ୟକ ହୋଇଥାଏ:",
            bulletsOr = listOf(
                "ଆଧାର କାର୍ଡ, ପ୍ୟାନ୍ କାର୍ଡ ଓ ପାସ୍‌ପୋର୍ଟ୍ ଫଟୋ।",
                "ସାମ୍ପ୍ରତିକ ବିଦ୍ୟୁତ୍ ବିଲ୍ ଓ ଘର/ଜମି ମାଲିକାନା ପ୍ରମାଣ।",
                "ବ୍ୟାଙ୍କ୍ ଷ୍ଟେଟ୍‌ମେଣ୍ଟ୍ ଓ ଆୟ ପ୍ରମାଣ (ବ୍ୟାଙ୍କ୍‌ର ଆବଶ୍ୟକତା ଅନୁସାରେ)।"
            )
        ),
        GalleryInfoSection(
            titleEn = "5. Quotation & Project Cost",
            titleOr = "୫. କୋଟେସନ୍ ଓ ପ୍ରକଳ୍ପ ମୂଲ୍ୟ",
            bodyOr = "ସ୍ଥଳ ପରିଦର୍ଶନ ପରେ BIPSA SOLAR ଠାରୁ ସ୍ପଷ୍ଟ ଲିଖିତ କୋଟେସନ୍ (kW କ୍ଷମତା, ପ୍ୟାନେଲ୍ ଓ ଇନଭର୍ଟର୍ ବିବରଣୀ, ଷ୍ଟ୍ରକ୍ଚର୍ ଓ ସଂସ୍ଥାପନ ଖର୍ଚ୍ଚ) ନିଅନ୍ତୁ ଏବଂ ଏହାକୁ ବ୍ୟାଙ୍କ୍‌ରେ ଦାଖଲ କରନ୍ତୁ।"
        ),
        GalleryInfoSection(
            titleEn = "6. Loan Application, Verification & Approval",
            titleOr = "୬. ଋଣ ଆବେଦନ, ବ୍ୟାଙ୍କ୍ ଯାଞ୍ଚ ଓ ଅନୁମୋଦନ",
            bodyOr = "କୋଟେସନ୍ ଓ KYC ସହିତ ବ୍ୟାଙ୍କ୍ ଋଣ ଫର୍ମ ଦାଖଲ କରନ୍ତୁ। ବ୍ୟାଙ୍କ୍ କାଗଜପତ୍ର ଯାଞ୍ଚ ଓ ପ୍ରଯୁଜ୍ୟ ସ୍ଥଳ/ଆୟ ଯାଞ୍ଚ ସମ୍ପୂର୍ଣ୍ଣ କଲା ପରେ ନିଜ ନିୟମ ଅନୁସାରେ ମଞ୍ଜୁରୀ ପତ୍ର (Sanction Letter) ଜାରି କରେ।"
        ),
        GalleryInfoSection(
            titleEn = "7. Disbursement, Installation & Repayment",
            titleOr = "୭. ଋଣ ଅର୍ଥ ବିତରଣ, ସଂସ୍ଥାପନ ଓ ପରିଶୋଧ",
            bodyOr = "ଅନୁମୋଦନ ପରେ ବ୍ୟାଙ୍କ୍ ନିୟମ ଅନୁସାରେ ଭେଣ୍ଡର୍ କିମ୍ବା ଋଣ ଆକାଉଣ୍ଟ୍‌କୁ ପର୍ଯ୍ୟାୟକ୍ରମେ ଅର୍ଥ ବିତରଣ କରେ। ସୋଲାର୍ ପ୍ଲାଣ୍ଟ୍ ସଂସ୍ଥାପନ ଓ କମିଶନିଂ ପରେ ଧାର୍ଯ୍ୟ ମାସିକ କିସ୍ତି (EMI) ଅନୁସାରେ ଋଣ ପରିଶୋଧ ଆରମ୍ଭ ହୁଏ।"
        )
    )

    val diagramComponents: Map<SolarDiagramType, List<DiagramComponentInfo>> = mapOf(
        SolarDiagramType.ON_GRID to listOf(
            DiagramComponentInfo("Solar Panels (PV Array)", "ସୋଲାର୍ ପ୍ୟାନେଲ୍", "ସୂର୍ଯ୍ୟାଲୋକକୁ DC ବିଦ୍ୟୁତ୍ ଶକ୍ତିରେ ପରିଣତ କରେ।"),
            DiagramComponentInfo("DC Protection (DCDB / SPD)", "DC ସୁରକ୍ଷା ବକ୍ସ", "ଅତ୍ୟଧିକ କରେଣ୍ଟ୍ ଓ ବଜ୍ରପାତ ସର୍ଜ୍‌ରୁ DC ସର୍କିଟ୍ ଓ ଇନଭର୍ଟର୍‌କୁ ସୁରକ୍ଷା ଦିଏ।"),
            DiagramComponentInfo("Grid-Tied Inverter", "ଗ୍ରିଡ୍-ଟାଇଡ୍ ଇନଭର୍ଟର୍", "DC ବିଦ୍ୟୁତ୍‌କୁ ଗ୍ରିଡ୍ ସହିତ ସମନ୍ୱିତ AC ବିଦ୍ୟୁତ୍‌ରେ ପରିଣତ କରେ ଏବଂ ଗ୍ରିଡ୍ ବନ୍ଦ ହେଲେ ଆଣ୍ଟି-ଆଇଲ୍ୟାଣ୍ଡିଂ ସୁରକ୍ଷା ଦିଏ।"),
            DiagramComponentInfo("AC Protection & Distribution Board", "AC ସୁରକ୍ଷା / ବିତରଣ ବୋର୍ଡ", "MCB, RCCB ଓ AC SPD ମାଧ୍ୟମରେ ଘରୋଇ ଲୋଡ୍‌କୁ ନିରାପଦ ବିଦ୍ୟୁତ୍ ପଠାଏ।"),
            DiagramComponentInfo("Bidirectional Net Meter", "ବାଇ-ଡିରେକ୍ସନାଲ୍ ନେଟ୍ ମିଟର୍", "ଗ୍ରିଡ୍‌ରୁ ନିଆଯାଇଥିବା (Import) ଓ ଗ୍ରିଡ୍‌କୁ ପଠାଯାଇଥିବା (Export) ବିଦ୍ୟୁତ୍ ୟୁନିଟ୍ ମାପେ।"),
            DiagramComponentInfo("Electricity Grid (DISCOM)", "ବିଦ୍ୟୁତ୍ ଗ୍ରିଡ୍", "ଅତିରିକ୍ତ ସୌର ବିଦ୍ୟୁତ୍ ଗ୍ରହଣ କରେ ଏବଂ ରାତିରେ କିମ୍ବା ଅଧିକ ଲୋଡ୍ ବେଳେ ବିଦ୍ୟୁତ୍ ଯୋଗାଏ।")
        ),
        SolarDiagramType.OFF_GRID to listOf(
            DiagramComponentInfo("Solar Panels (PV Array)", "ସୋଲାର୍ ପ୍ୟାନେଲ୍", "ଦିନରେ ସୂର୍ଯ୍ୟାଲୋକରୁ DC ବିଦ୍ୟୁତ୍ ଉତ୍ପାଦନ କରେ।"),
            DiagramComponentInfo("Solar Charge Controller / Off-Grid Inverter", "ଚାର୍ଜ କଣ୍ଟ୍ରୋଲର୍ / ଅଫ୍-ଗ୍ରିଡ୍ ଇନଭର୍ଟର୍", "ବ୍ୟାଟେରୀକୁ ସୁରକ୍ଷିତ ଭାବେ ଚାର୍ଜ କରେ ଏବଂ DC କୁ ଘରୋଇ AC ବିଦ୍ୟୁତ୍‌ରେ ପରିଣତ କରେ।"),
            DiagramComponentInfo("Battery Bank", "ବ୍ୟାଟେରୀ ବ୍ୟାଙ୍କ୍", "ରାତିରେ କିମ୍ବା ମେଘୁଆ ପାଗରେ ବ୍ୟବହାର ପାଇଁ ସୌର ଶକ୍ତି ସଞ୍ଚୟ କରି ରଖେ।"),
            DiagramComponentInfo("Protected AC Distribution Board", "ସୁରକ୍ଷିତ AC ବିତରଣ ବୋର୍ଡ", "MCB/RCCB ସୁରକ୍ଷା ସହିତ ଘରର ଲୋଡ୍‌ଗୁଡ଼ିକୁ ବିଦ୍ୟୁତ୍ ବଣ୍ଟନ କରେ।"),
            DiagramComponentInfo("Home Loads", "ଘରୋଇ ଲୋଡ୍", "ବଲ୍ବ, ପଙ୍ଖା, ଟିଭି ଓ ଅନ୍ୟାନ୍ୟ ଅନୁମୋଦିତ ଘରୋଇ ଉପକରଣ।")
        ),
        SolarDiagramType.HYBRID to listOf(
            DiagramComponentInfo("Solar Panels (PV Array)", "ସୋଲାର୍ ପ୍ୟାନେଲ୍", "ଘରୋଇ ବ୍ୟବହାର, ବ୍ୟାଟେରୀ ଚାର୍ଜିଂ ଓ ଗ୍ରିଡ୍ ରପ୍ତାନୀ ପାଇଁ DC ଶକ୍ତି ଉତ୍ପାଦନ କରେ।"),
            DiagramComponentInfo("Hybrid Inverter (with DC/AC Protection)", "ହାଇବ୍ରିଡ୍ ଇନଭର୍ଟର୍ (ସୁରକ୍ଷା ସହ)", "ସୋଲାର୍, ବ୍ୟାଟେରୀ ଓ ଗ୍ରିଡ୍ ମଧ୍ୟରେ ଶକ୍ତି ପ୍ରବାହକୁ ସ୍ୱୟଂଚାଳିତ ଭାବେ ନିୟନ୍ତ୍ରଣ କରେ।"),
            DiagramComponentInfo("Battery Bank (Bidirectional)", "ବ୍ୟାଟେରୀ ବ୍ୟାଙ୍କ୍", "ବିଦ୍ୟୁତ୍ କାଟ୍ ସମୟରେ ବ୍ୟାକ୍‌ଅପ୍ ଦେବା ପାଇଁ ଚାର୍ଜ ଓ ଡିସ୍‌ଚାର୍ଜ ହୁଏ।"),
            DiagramComponentInfo("Protected Home Loads", "ଘରୋଇ ଲୋଡ୍", "ଦିନ ଓ ରାତିରେ ନିରବଚ୍ଛିନ୍ନ ସୁରକ୍ଷିତ AC ବିଦ୍ୟୁତ୍ ପାଏ।"),
            DiagramComponentInfo("Electricity Grid & Net Meter", "ବିଦ୍ୟୁତ୍ ଗ୍ରିଡ୍ ଓ ନେଟ୍ ମିଟର୍", "ଅତିରିକ୍ତ ସୌର ଶକ୍ତି ରପ୍ତାନୀ ଓ ଆବଶ୍ୟକ ସମୟରେ ଗ୍ରିଡ୍ ସହାୟତା ଯୋଗାଏ।")
        )
    )

    val agriFenceSections: List<GalleryInfoSection> = listOf(
        GalleryInfoSection(
            titleEn = "What is a Certified Agricultural Electric Fence Energizer?",
            titleOr = "ସାର୍ଟିଫାଏଡ୍ କୃଷି ଇଲେକ୍ଟ୍ରିକ୍ ଫେନ୍ସ ଏନର୍ଜାଇଜର୍ (ଝଟକା ମେସିନ୍) କ’ଣ?",
            bodyOr = "ସାର୍ଟିଫାଏଡ୍ କୃଷି ଇଲେକ୍ଟ୍ରିକ୍ ଫେନ୍ସ ଏନର୍ଜାଇଜର୍ ହେଉଛି ଏକ ବ୍ୟବସାୟିକ ଭାବେ ନିର୍ମିତ ନିରାପଦ କୃଷି ସୁରକ୍ଷା ଯନ୍ତ୍ର, ଯାହା ଜମିର ଚାରିପାଖରେ ଲାଗିଥିବା ଇନସୁଲେଟେଡ୍ ତାରରେ ଅତି କ୍ଷୁଦ୍ର ସମୟର ନିୟନ୍ତ୍ରିତ ପଲ୍ସ (Low-Energy Timed Pulses) ପଠାଇ ଫସଲକୁ ବୁଲା ପଶୁଙ୍କ ଠାରୁ ସୁରକ୍ଷା ଦିଏ।"
        ),
        GalleryInfoSection(
            titleEn = "How a Certified Solar Energizer Works",
            titleOr = "ସାର୍ଟିଫାଏଡ୍ ସୋଲାର୍ ଏନର୍ଜାଇଜର୍ କିପରି କାମ କରେ?",
            bodyOr = "ଏକ ଛୋଟ ସୋଲାର୍ ପ୍ୟାନେଲ୍ ଦିନରେ 12V ବ୍ୟାଟେରୀକୁ ଚାର୍ଜ କରେ। ସାର୍ଟିଫାଏଡ୍ ଏନର୍ଜାଇଜର୍ ସେହି ନିମ୍ନ-ଭୋଲ୍ଟେଜ୍ ବ୍ୟାଟେରୀ ଶକ୍ତିକୁ ସେକେଣ୍ଡର ଅତି କ୍ଷୁଦ୍ର ଅଂଶ ପାଇଁ ସୀମିତ ଶକ୍ତି ବିଶିଷ୍ଟ ପଲ୍ସରେ ପରିଣତ କରେ—ଯାହା କେବଳ ଭୟ ସୃଷ୍ଟି କରି ପଶୁକୁ ଦୂରେଇ ରଖେ, କୌଣସି କ୍ଷତି କରେ ନାହିଁ।"
        ),
        GalleryInfoSection(
            titleEn = "Posts, Insulators, Warning Signs & Earthing",
            titleOr = "ଖୁଣ୍ଟ, ଇନସୁଲେଟର୍, ସତର୍କତା ଫଳକ ଓ ଆର୍ଥିଂ ଧାରଣା",
            bodyOr = "ଏକ ନିରାପଦ ଓ କାର୍ଯ୍ୟକ୍ଷମ ସୋଲାର୍ ଫେନ୍ସ ପାଇଁ ପ୍ରତ୍ୟେକ ଉପାଦାନ ମାନକ ହେବା ଆବଶ୍ୟକ:",
            bulletsOr = listOf(
                "ଖୁଣ୍ଟ ଓ ଇନସୁଲେଟର୍: ତାରକୁ ଖୁଣ୍ଟ ଠାରୁ ଅଲଗା ରଖିବା ପାଇଁ ଉଚ୍ଚ-ମାନର ସେରାମିକ୍ କିମ୍ବା ପଲିମର୍ ଇନସୁଲେଟର୍ ବ୍ୟବହାର ହୁଏ।",
                "ଆର୍ଥିଂ (Earthing): ଏନର୍ଜାଇଜର୍ ସଠିକ୍ କାମ କରିବା ପାଇଁ ଓଦା ମାଟିରେ ମାନକ ଆର୍ଥିଂ ରଡ୍ ଲଗାଯାଏ (ଘରୋଇ ବିଦ୍ୟୁତ୍ ଆର୍ଥିଂ ଠାରୁ ସମ୍ପୂର୍ଣ୍ଣ ଅଲଗା)।",
                "ସତର୍କତା ଫଳକ (Warning Signs): ରାସ୍ତା ପାଖ ଓ ପ୍ରବେଶ ଦ୍ୱାରରେ ସ୍ପଷ୍ଟ ହଳଦିଆ ଚେତାବନୀ ବୋର୍ଡ ନିୟମିତ ଦୂରତାରେ ଲଗାଇବା ବାଧ୍ୟତାମୂଳକ।"
            )
        ),
        GalleryInfoSection(
            titleEn = "Safe Maintenance & Routine Inspection",
            titleOr = "ନିରାପଦ ରକ୍ଷଣାବେକ୍ଷଣ ଓ ନିୟମିତ ଯାଞ୍ଚ",
            bodyOr = "ଯେକୌଣସି ଯାଞ୍ଚ କିମ୍ବା ସଫାଇ କରିବା ପୂର୍ବରୁ ସର୍ବଦା ଏନର୍ଜାଇଜର୍ ସୁଇଚ୍ ବନ୍ଦ (OFF) କରନ୍ତୁ।",
            bulletsOr = listOf(
                "ତାରରେ ଲାଗୁଥିବା ଘାସ, ଡାଳ କିମ୍ବା ଲତା ନିୟମିତ ସଫା କରନ୍ତୁ (ଏନର୍ଜାଇଜର୍ ବନ୍ଦ କରି)।",
                "ସୋଲାର୍ ପ୍ୟାନେଲ୍ ଉପରୁ ଧୂଳି ପୋଛି ସଫା ରଖନ୍ତୁ ଏବଂ ବ୍ୟାଟେରୀ ଇଣ୍ଡିକେଟର୍ ଯାଞ୍ଚ କରନ୍ତୁ।",
                "ଭଙ୍ଗା ଇନସୁଲେଟର୍, ଢିଲା ତାର କିମ୍ବା କ୍ଷତିଗ୍ରସ୍ତ ସତର୍କତା ବୋର୍ଡ ତୁରନ୍ତ ଯୋଗ୍ୟ ଟେକ୍ନିସିଆନ୍‌ଙ୍କ ଦ୍ୱାରା ବଦଳାନ୍ତୁ।"
            )
        ),
        GalleryInfoSection(
            titleEn = "Animal & Human Safety Precautions",
            titleOr = "ପଶୁ ଓ ମାନବ ସୁରକ୍ଷା ସତର୍କତା",
            bodyOr = "କୃଷି ଫେନ୍ସ କେବଳ ସୁରକ୍ଷିତ ଓ ଆଇନ-ସମ୍ମତ ଭାବେ ବ୍ୟବହାର ହେବା ଉଚିତ:",
            bulletsOr = listOf(
                "କେବଳ ମାନକ ସାର୍ଟିଫାଏଡ୍ ପଲ୍ସ ଏନର୍ଜାଇଜର୍ ବ୍ୟବହାର କରନ୍ତୁ—କେବେବି ଘରୋଇ 230V AC ମେନ୍ସ କିମ୍ବା କଣ୍ଟା ତାର (Barbed Wire) ସହିତ ଯୋଡ଼ନ୍ତୁ ନାହିଁ।",
                "ଶିଶୁ, ଚାଷୀ ଓ ପଥଚାରୀଙ୍କ ସୁରକ୍ଷା ପାଇଁ ଇନସୁଲେଟେଡ୍ ଗେଟ୍ ହ୍ୟାଣ୍ଡେଲ୍ ଓ ସ୍ପଷ୍ଟ ସତର୍କତା ଚିହ୍ନ ଲଗାନ୍ତୁ।",
                "ଗୋଟିଏ ତାର ଲାଇନ୍‌ରେ କେବେବି ଏକାଧିକ ଏନର୍ଜାଇଜର୍ ସଂଯୋଗ କରନ୍ତୁ ନାହିଁ।",
                "ସ୍ଥାନୀୟ ବିଦ୍ୟୁତ୍ ଓ ବନ୍ୟପ୍ରାଣୀ ସୁରକ୍ଷା ନିୟମାବଳୀ କଡ଼ାକଡ଼ି ଭାବେ ପାଳନ କରନ୍ତୁ।"
            )
        )
    )

    val galleryPhotos: List<GalleryPhotoItem> = listOf(
        GalleryPhotoItem(
            id = "photo_pm_surya_home",
            category = GalleryCategoryId.PM_SURYA_GHAR,
            imageResId = R.drawable.img_gallery_pm_surya_ghar_1796837773245,
            titleEn = "Residential Rooftop Solar Home",
            titleOr = "ଆବାସିକ ଛାତରେ ପିଏମ୍ ସୂର୍ଯ୍ୟ ଘର ସୋଲାର୍ ପ୍ଲାଣ୍ଟ୍",
            explanationOr = "ଆବାସିକ ଘରର ଛାତରେ ବସାଯାଇଥିବା ଅନ୍-ଗ୍ରିଡ୍ ସୋଲାର୍ ପ୍ୟାନେଲ୍ ପରିବାରର ଦୈନନ୍ଦିନ ବିଦ୍ୟୁତ୍ ଚାହିଦା ପୂରଣ କରେ ଏବଂ ଅତିରିକ୍ତ ବିଦ୍ୟୁତ୍ ଗ୍ରିଡ୍‌କୁ ପଠାଏ।",
            caption = "PM Surya Ghar · Residential RCC Rooftop Solar"
        ),
        GalleryPhotoItem(
            id = "photo_sunrise_solar",
            category = GalleryCategoryId.PM_SURYA_GHAR,
            imageResId = R.drawable.solar_farm_golden_sunrise_1796831886630,
            titleEn = "Clean Solar Energy at Golden Sunrise",
            titleOr = "ସୁନେଲି ସୂର୍ଯ୍ୟୋଦୟରେ ସ୍ୱଚ୍ଛ ସୌରଶକ୍ତି ଉତ୍ପାଦନ",
            explanationOr = "ସୂର୍ଯ୍ୟଙ୍କ ପ୍ରଥମ କିରଣ ପଡ଼ିବା ମାତ୍ରେ ସୋଲାର୍ ପ୍ୟାନେଲ୍ ପ୍ରଦୂଷଣମୁକ୍ତ ସ୍ୱଚ୍ଛ ବିଦ୍ୟୁତ୍ ଉତ୍ପାଦନ ଆରମ୍ଭ କରେ।",
            caption = "Clean Energy · Sustainable Growth for Odisha Homes"
        ),
        GalleryPhotoItem(
            id = "photo_structure_install",
            category = GalleryCategoryId.INSTALLATION_GUIDE,
            imageResId = R.drawable.img_gallery_solar_structure_1796837775336,
            titleEn = "Certified Mounting Structure & Panel Fixing",
            titleOr = "ସୁରକ୍ଷିତ ଷ୍ଟ୍ରକ୍ଚର୍ ଓ ସୋଲାର୍ ପ୍ୟାନେଲ୍ ସଂସ୍ଥାପନ",
            explanationOr = "ସେଫ୍ଟି ହେଲମେଟ୍ ଓ ହାର୍ନେସ୍ ପିନ୍ଧି ପ୍ରଶିକ୍ଷିତ ଟେକ୍ନିସିଆନ୍‌ମାନେ ଗାଲଭାନାଇଜ୍‌ଡ୍ ଷ୍ଟ୍ରକ୍ଚର୍ ଉପରେ ସୋଲାର୍ ପ୍ୟାନେଲ୍ ସ୍ଥାପନ କରୁଛନ୍ତି।",
            caption = "Steps 4 & 5 · Structure Mounting & Panel Fixing"
        ),
        GalleryPhotoItem(
            id = "photo_technicians_work",
            category = GalleryCategoryId.INSTALLATION_GUIDE,
            imageResId = R.drawable.img_solar_installation_1796830118626,
            titleEn = "Rooftop Inspection & Commissioning Check",
            titleOr = "ଛାତ ପରିଦର୍ଶନ, ପ୍ୟାନେଲ୍ ଯାଞ୍ଚ ଓ କମିଶନିଂ",
            explanationOr = "ସଂସ୍ଥାପନ ପରେ ପ୍ରତ୍ୟେକ ପ୍ୟାନେଲ୍ ସଂଯୋଗ, କୋଣ ଓ ସୁରକ୍ଷା ମାନଦଣ୍ଡ ଯାଞ୍ଚ କରାଯାଇ ପ୍ଲାଣ୍ଟ୍ ହସ୍ତାନ୍ତର କରାଯାଏ।",
            caption = "Step 10 · Quality Testing & Commissioning"
        ),
        GalleryPhotoItem(
            id = "photo_loan_guide",
            category = GalleryCategoryId.SOLAR_LOAN,
            imageResId = R.drawable.img_gallery_solar_loan_1796837777294,
            titleEn = "Bank Solar Loan & Quotation Planning",
            titleOr = "ବ୍ୟାଙ୍କ୍ ସୋଲାର୍ ଋଣ ଓ କୋଟେସନ୍ ପରାମର୍ଶ",
            explanationOr = "ସୋଲାର୍ ପ୍ରକଳ୍ପ କୋଟେସନ୍, KYC କାଗଜପତ୍ର ଏବଂ ବ୍ୟାଙ୍କ୍‌ର ବର୍ତ୍ତମାନର ସର୍ତ୍ତାବଳୀ ବୁଝି ନିଷ୍ପତ୍ତି ନେବା ସବୁଠାରୁ ଉତ୍ତମ ଉପାୟ।",
            caption = "Solar Financing · Verify Terms Directly with Your Bank"
        ),
        GalleryPhotoItem(
            id = "photo_inverter_netmeter",
            category = GalleryCategoryId.ELECTRICAL_DIAGRAMS,
            imageResId = R.drawable.img_gallery_inverter_netmeter_1796837775451,
            titleEn = "Inverter, AC/DC Protection Boxes & Net Meter",
            titleOr = "ସୋଲାର୍ ଇନଭର୍ଟର୍, AC/DC ସୁରକ୍ଷା ବକ୍ସ ଓ ନେଟ୍ ମିଟର୍",
            explanationOr = "ଏକ ସୁବ୍ୟବସ୍ଥିତ ସୋଲାର୍ ଇନଭର୍ଟର୍, DC ଆଇସୋଲେଟର୍/DCDB, ACDB ଏବଂ ବାଇ-ଡିରେକ୍ସନାଲ୍ ନେଟ୍ ମିଟର୍ କାନ୍ଥରେ ନିରାପଦ ଭାବେ ସ୍ଥାପିତ ହୋଇଛି।",
            caption = "Electrical Architecture · Professional Wall Setup"
        ),
        GalleryPhotoItem(
            id = "photo_solar_home_hero",
            category = GalleryCategoryId.ELECTRICAL_DIAGRAMS,
            imageResId = R.drawable.img_solar_hero_1796830117474,
            titleEn = "Integrated Home & Agri Solar Ecosystem",
            titleOr = "ଆଧୁନିକ ଘରୋଇ ଓ କୃଷି ସୋଲାର୍ ବ୍ୟବସ୍ଥା",
            explanationOr = "ଅନ୍-ଗ୍ରିଡ୍, ଅଫ୍-ଗ୍ରିଡ୍ ଓ ହାଇବ୍ରିଡ୍ ବ୍ୟବସ୍ଥା ମାଧ୍ୟମରେ ଘର ଓ କୃଷି କ୍ଷେତ୍ରରେ ବିଶ୍ୱସନୀୟ ସୌର ବିଦ୍ୟୁତ୍ ମିଳେ।",
            caption = "On-Grid · Off-Grid · Hybrid Applications"
        ),
        GalleryPhotoItem(
            id = "photo_agri_fence",
            category = GalleryCategoryId.AGRI_FENCE,
            imageResId = R.drawable.img_gallery_agri_fence_1796837779206,
            titleEn = "Certified Solar Agricultural Fence Energizer",
            titleOr = "ସାର୍ଟିଫାଏଡ୍ ସୋଲାର୍ କୃଷି ଫେନ୍ସ ଏନର୍ଜାଇଜର୍ ଓ ସତର୍କତା ଫଳକ",
            explanationOr = "ସୋଲାର୍ ପ୍ୟାନେଲ୍, ସାର୍ଟିଫାଏଡ୍ ପଲ୍ସ ଏନର୍ଜାଇଜର୍, ସେରାମିକ୍ ଇନସୁଲେଟର୍ ଓ ହଳଦିଆ ସତର୍କତା ବୋର୍ଡ ସହିତ ନିରାପଦ କୃଷି ଫେନ୍ସ ବ୍ୟବସ୍ଥା।",
            caption = "Compliant Solar Energizer · Insulators & Warning Sign"
        ),
        GalleryPhotoItem(
            id = "photo_agri_fields",
            category = GalleryCategoryId.AGRI_FENCE,
            imageResId = R.drawable.img_onboarding_agri_1796830119232,
            titleEn = "Solar-Powered Sustainable Agriculture",
            titleOr = "ସୌରଶକ୍ତି ଚାଳିତ ନିରାପଦ ଓ ସମୃଦ୍ଧ କୃଷି",
            explanationOr = "ସୋଲାର୍ ଜଳସେଚନ ଓ ନିରାପଦ ଫସଲ ସୁରକ୍ଷା ବ୍ୟବସ୍ଥା ଚାଷୀଙ୍କ ଉତ୍ପାଦନ ବୃଦ୍ଧି ଓ ଖର୍ଚ୍ଚ ହ୍ରାସରେ ସହାୟକ ହୁଏ।",
            caption = "BIPSA SOLAR & AGRI SOLUTION · Green Farmland"
        )
    )

    fun photosForCategory(category: GalleryCategoryId): List<GalleryPhotoItem> =
        galleryPhotos.filter { it.category == category }

    /**
     * Pure mathematical EMI formula for educational illustration only.
     * Users enter their own illustrative amount, rate, and tenure — never a bank offer or quote.
     */
    fun calculateMonthlyEmi(
        principalAmount: Double,
        annualInterestRatePercent: Double,
        tenureMonths: Int
    ): EmiCalculationResult {
        if (principalAmount <= 0.0 || tenureMonths <= 0) {
            return EmiCalculationResult(0.0, 0.0, 0.0)
        }
        val monthlyRate = (annualInterestRatePercent.coerceAtLeast(0.0) / 12.0) / 100.0
        val emi = if (monthlyRate == 0.0) {
            principalAmount / tenureMonths.toDouble()
        } else {
            val factor = (1.0 + monthlyRate).pow(tenureMonths.toDouble())
            (principalAmount * monthlyRate * factor) / (factor - 1.0)
        }
        val totalPayment = emi * tenureMonths.toDouble()
        val totalInterest = (totalPayment - principalAmount).coerceAtLeast(0.0)
        return EmiCalculationResult(
            monthlyEmi = emi,
            totalPayment = totalPayment,
            totalInterest = totalInterest
        )
    }
}
