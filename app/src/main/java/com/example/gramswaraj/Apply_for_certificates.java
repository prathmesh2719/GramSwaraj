    package com.example.gramswaraj;

    import android.app.Activity;
    import android.content.ContentValues;
    import android.content.Intent;
    import android.database.Cursor;
    import android.database.sqlite.SQLiteDatabase;
    import android.net.Uri;
    import android.os.Bundle;
    import android.view.LayoutInflater;
    import android.view.View;
    import android.view.ViewGroup;
    import android.widget.Button;
    import android.widget.Toast;

    import androidx.activity.result.ActivityResultLauncher;
    import androidx.activity.result.contract.ActivityResultContracts;
    import androidx.annotation.NonNull;
    import androidx.annotation.Nullable;
    import androidx.cardview.widget.CardView;
    import androidx.fragment.app.Fragment;

    import com.github.dhaval2404.imagepicker.ImagePicker;
    import com.google.android.material.bottomsheet.BottomSheetDialog;
    import com.google.android.material.textfield.TextInputEditText;

    public class Apply_for_certificates extends Fragment {

        String loggeduser;
        String ServiceProvider, tal, dist, vill;
        CardView cardCaste, cardIncome, cardDomicile, cardDeath,
                cardMarriage, cardNonCreamy, cardResidence,
                cardSmallFamily, cardUnemployment;

        // Document URIs storage
        private Uri uriUID, uriBirth, uriLC, uriResidence;
        // Global variables madhe he add kara
        private Uri uriCasteAadhar, uriCastePan, uriCasteAffidavit, uriCasteFather;
        private Uri uriDeathAadhar, uriDeathMedical;
        private Uri uriIncomeAadhar, uriIncomePan, uriIncomeBirth, uriIncomeSalary;
        private Uri uriMarriageUID, uriMarriageBirth, uriMarriageElectricity, uriMarriageProof,uriMarriageGroom,uriMarriageBride;
        private Uri uriNclUID, uriNclPan, uriNclIncome, uriNclCaste;
        private Uri uriResiUID, uriResiPan, uriResiRent;
        private Uri uriSF_UID, uriSF_Birth, uriSF_Ration, uriSF_Affidavit;
        private Uri uriUnemp_UID, uriUnemp_Edu, uriUnemp_Resi, uriUnemp_Affidavit;
        private String currentDocType = "";
        DBHelper dbHelper;

        // Image Picker Launcher logic
        private final ActivityResultLauncher<Intent> imagePickerLauncher =
                registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri fileUri = result.getData().getData();
                        handleImageResult(fileUri);
                    } else if (result.getResultCode() == ImagePicker.RESULT_ERROR) {
                        Toast.makeText(getContext(), ImagePicker.getError(result.getData()), Toast.LENGTH_SHORT).show();
                    }
                });

        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
            View view = inflater.inflate(R.layout.fragment_apply_for_certificates, container, false);

            if (getArguments() != null) {
                loggeduser = getArguments().getString("username");
            }

            dbHelper = new DBHelper(getContext());

            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor loc = db.rawQuery("SELECT dist, tal, vill FROM users WHERE username=?", new String[]{loggeduser});
            if (loc != null && loc.moveToFirst()) {
                dist = loc.getString(0);
                tal = loc.getString(1);
                vill = loc.getString(2);
                loc.close();
            }
            Cursor sp = db.rawQuery("SELECT username FROM users WHERE role='serviceProvider' AND dist=? AND tal=? AND vill=?",
                    new String[]{dist, tal, vill});

            if (sp != null && sp.moveToFirst()) {
                ServiceProvider = sp.getString(0);
                sp.close();
            }


            // Initialize Cards
            cardCaste = view.findViewById(R.id.cardCaste);
            cardIncome = view.findViewById(R.id.cardIncome);
            cardDomicile = view.findViewById(R.id.cardDomicile);

            cardDeath = view.findViewById(R.id.cardDeath);
            cardMarriage = view.findViewById(R.id.cardMarriage);
            cardNonCreamy = view.findViewById(R.id.cardNonCreamy);
            cardResidence = view.findViewById(R.id.cardResidence);

            cardSmallFamily = view.findViewById(R.id.cardSmallFamily);
            cardUnemployment = view.findViewById(R.id.cardUnemployment);

            // Click on Domicile
            cardDomicile.setOnClickListener(v -> openDomicileForm());
            cardCaste.setOnClickListener(v -> openCasteForm());
            cardDeath.setOnClickListener(view1 -> openDeathForm());
            cardIncome.setOnClickListener(v -> openIncomeForm());
            cardMarriage.setOnClickListener(view1 -> openMarriageForm());
            cardNonCreamy.setOnClickListener(v -> openNclForm());
            cardResidence.setOnClickListener(v -> openResidentForm());
            cardSmallFamily.setOnClickListener(v -> openSmallFamilyForm());
            cardUnemployment.setOnClickListener(v -> openUnemployedForm());
            return view;
        }

        private void openDomicileForm() {
            BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
            View v = getLayoutInflater().inflate(R.layout.dialog_domicile_form, null);

            // Find IDs inside BottomSheet
            TextInputEditText etName = v.findViewById(R.id.etFullName);
            TextInputEditText etVillage = v.findViewById(R.id.etVillage);
            TextInputEditText etTaluka = v.findViewById(R.id.etTaluka);
            TextInputEditText etDist = v.findViewById(R.id.etDistrict);

            Button btnUID = v.findViewById(R.id.btnUploadUID);
            Button btnBirthDoc = v.findViewById(R.id.btnUploadBirth);
            Button btnLC = v.findViewById(R.id.btnUploadLC);
            Button btnRes = v.findViewById(R.id.btnUploadResidence);
            Button btnSubmit = v.findViewById(R.id.btnSubmitDomicile);

            // Upload Button Listeners
            btnUID.setOnClickListener(view -> pickImage("UID"));
            btnBirthDoc.setOnClickListener(view -> pickImage("BIRTH"));
            btnLC.setOnClickListener(view -> pickImage("LC"));
            btnRes.setOnClickListener(view -> pickImage("RESIDENCE"));

            // Validation & Submit
            btnSubmit.setOnClickListener(view -> {
                String name = etName.getText().toString().trim();
                String village = etVillage.getText().toString().trim();
                String taluka = etTaluka.getText().toString().trim();
                String dist = etDist.getText().toString().trim();
                String[] domicileNames = {"Aadhar Card", "Birth Certificate", "Leaving Certificate", "Residence Proof"};

                if (name.isEmpty() || village.isEmpty() || taluka.isEmpty() || dist.isEmpty()) {
                    Toast.makeText(getContext(), "Krupaya sagle details bhara!", Toast.LENGTH_SHORT).show();
                } else if (uriUID == null || uriBirth == null || uriLC == null || uriResidence == null) {
                    Toast.makeText(getContext(), "Sagle documents upload kara!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Arj yashasviritya sadar jhala!", Toast.LENGTH_LONG).show();
                    saveApplicationToDB("Domicile Certificate", name, vill, tal, dist,domicileNames, uriUID, uriBirth, uriLC, uriResidence);
                    dialog.dismiss();
                    // Ithe tu data Firebase kiva Database la pathvu shakto
                }
            });

            dialog.setContentView(v);
            dialog.show();
        }

        private void openCasteForm() {
            BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
            // Tu pathavlela Caste XML ithe inflate kara
            View v = getLayoutInflater().inflate(R.layout.dialog_caste_form, null);

            // EditTexts शोधणे (XML IDs pramane)
            TextInputEditText etName = v.findViewById(R.id.ecFullName);
            TextInputEditText etVillage = v.findViewById(R.id.ecVillage);
            TextInputEditText etTaluka = v.findViewById(R.id.ecTaluka);
            TextInputEditText etDist = v.findViewById(R.id.ecDistrict);

            // Buttons शोधणे
            Button btnAadhar = v.findViewById(R.id.CbtnUploadAadhar);
            Button btnPan = v.findViewById(R.id.CbtnUploadpan);
            Button btnAffidavit = v.findViewById(R.id.CbtnUploadaffidavit);
            Button btnFather = v.findViewById(R.id.CbtnUploadfather);
            Button btnSubmit = v.findViewById(R.id.btnSubmitcaste);

            // Image Picker Listeners (Unique tags vaprun)
            btnAadhar.setOnClickListener(view -> pickImage("CASTE_AADHAR"));
            btnPan.setOnClickListener(view -> pickImage("CASTE_PAN"));
            btnAffidavit.setOnClickListener(view -> pickImage("CASTE_AFFIDAVIT"));
            btnFather.setOnClickListener(view -> pickImage("CASTE_FATHER"));

            // Validation & Submit
            btnSubmit.setOnClickListener(view -> {
                String name = etName.getText().toString().trim();
                String village = etVillage.getText().toString().trim();
                String taluka = etTaluka.getText().toString().trim();
                String dist = etDist.getText().toString().trim();
                String[] castecertificate = {"Aadhaar Card (UID)", "PAN Card", "Affidavit", "Caste Certificate of the Father"};

                if (name.isEmpty() || village.isEmpty() || taluka.isEmpty() || dist.isEmpty()) {
                    Toast.makeText(getContext(), "Krupaya sarv mahiti bhara!", Toast.LENGTH_SHORT).show();
                } else if (uriCasteAadhar == null || uriCastePan == null || uriCasteAffidavit == null || uriCasteFather == null) {
                    Toast.makeText(getContext(), "Sarv documents upload kara!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Caste Certificate arj yashasvi jhala!", Toast.LENGTH_LONG).show();
                    saveApplicationToDB("Caste Certificate", name, village, taluka, dist,castecertificate, uriCasteAadhar, uriCastePan, uriCasteAffidavit, uriCasteFather);
                    dialog.dismiss();

                    // Database code ithe yeil
                }
            });

            dialog.setContentView(v);
            dialog.show();
        }

        private void openDeathForm() {
            BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
            // Death Certificate cha XML layout inflate kara
            View v = getLayoutInflater().inflate(R.layout.dialog_death_form, null);

            // EditText शोधणे
            TextInputEditText etName = v.findViewById(R.id.edFullName);
            TextInputEditText etVillage = v.findViewById(R.id.edVillage);
            TextInputEditText etTaluka = v.findViewById(R.id.edTaluka);
            TextInputEditText etDist = v.findViewById(R.id.edDistrict);

            // Buttons शोधणे
            Button btnAadhar = v.findViewById(R.id.DbtnUploadAadhar);
            Button btnMedical = v.findViewById(R.id.DbtnUploadmedical);
            Button btnSubmit = v.findViewById(R.id.btnSubmitdeath);

            // Image Picker Listeners (Unique tags vapra)
            btnAadhar.setOnClickListener(view -> pickImage("DEATH_AADHAR"));
            btnMedical.setOnClickListener(view -> pickImage("DEATH_MEDICAL"));

            // Validation & Submit
            btnSubmit.setOnClickListener(view -> {
                String name = etName.getText().toString().trim();
                String village = etVillage.getText().toString().trim();
                String taluka = etTaluka.getText().toString().trim();
                String dist = etDist.getText().toString().trim();
                String[] Deathdocname = {"Aadhaar Card (UID)", "Medical Certificate of Cause of Death (MCCD)from the attending doctor"};

                if (name.isEmpty() || village.isEmpty() || taluka.isEmpty() || dist.isEmpty()) {
                    Toast.makeText(getContext(), "Krupaya sarv mahiti अचूक bhara!", Toast.LENGTH_SHORT).show();
                } else if (uriDeathAadhar == null || uriDeathMedical == null) {
                    Toast.makeText(getContext(), "Krupaya sagle documents upload kara!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Death Certificate arj sadar jhala!", Toast.LENGTH_LONG).show();
                    saveApplicationToDB("Death Certificate", name, village, taluka, dist,Deathdocname, uriDeathAadhar,uriDeathMedical);
                    dialog.dismiss();
                    // Ithe pudhche logic (Firebase etc.)
                }
            });

            dialog.setContentView(v);
            dialog.show();
        }

        private void openIncomeForm() {
            BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
            // Income Certificate cha XML layout inflate kara
            View v = getLayoutInflater().inflate(R.layout.dialog_income_form, null);

            // EditText शोधणे (IDs: eiFullName, eiVillage, eiTaluka, eiDistrict)
            TextInputEditText etName = v.findViewById(R.id.eiFullName);
            TextInputEditText etVillage = v.findViewById(R.id.eiVillage);
            TextInputEditText etTaluka = v.findViewById(R.id.eiTaluka);
            TextInputEditText etDist = v.findViewById(R.id.eiDistrict);

            // Buttons शोधणे
            Button btnAadhar = v.findViewById(R.id.IbtnUploadAadhar);
            Button btnPan = v.findViewById(R.id.IbtnUploadpan);
            Button btnBirth = v.findViewById(R.id.IbtnUploadbirth);
            Button btnSalary = v.findViewById(R.id.IbtnUploadsalary);
            Button btnSubmit = v.findViewById(R.id.btnSubmitincome);

            // Image Picker Listeners
            btnAadhar.setOnClickListener(view -> pickImage("INCOME_AADHAR"));
            btnPan.setOnClickListener(view -> pickImage("INCOME_PAN"));
            btnBirth.setOnClickListener(view -> pickImage("INCOME_BIRTH"));
            btnSalary.setOnClickListener(view -> pickImage("INCOME_SALARY"));

            // Validation & Submit
            btnSubmit.setOnClickListener(view -> {
                String name = etName.getText().toString().trim();
                String village = etVillage.getText().toString().trim();
                String taluka = etTaluka.getText().toString().trim();
                String dist = etDist.getText().toString().trim();
                String[] Incomedocname = {"Aadhaar Card (UID)", "PAN Card", "Birth Certificate", "Income proof like salary slips"};

                if (name.isEmpty() || village.isEmpty() || taluka.isEmpty() || dist.isEmpty()) {
                    Toast.makeText(getContext(), "Krupaya sarv mahiti bhara!", Toast.LENGTH_SHORT).show();
                } else if (uriIncomeAadhar == null || uriIncomePan == null || uriIncomeBirth == null || uriIncomeSalary == null) {
                    Toast.makeText(getContext(), "Sarv documents attach kara!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Income Certificate arj sadar jhala!", Toast.LENGTH_LONG).show();
                    saveApplicationToDB("Income Certificate", name, village, taluka, dist,Incomedocname, uriIncomeAadhar, uriIncomePan, uriIncomeBirth, uriIncomeSalary);
                    dialog.dismiss();
                    // Database integration ithe kara
                }
            });

            dialog.setContentView(v);
            dialog.show();
        }

        private void openMarriageForm() {
            BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
            View v = getLayoutInflater().inflate(R.layout.dialog_marriage_form, null);

            // EditTexts शोधणे
            TextInputEditText etName = v.findViewById(R.id.emFullName);
            TextInputEditText etbride = v.findViewById(R.id.emBrideFullName);
            TextInputEditText etVillage = v.findViewById(R.id.emVillage);
            TextInputEditText etTaluka = v.findViewById(R.id.emTaluka);
            TextInputEditText etDist = v.findViewById(R.id.emDistrict);

            // Buttons शोधणे
            Button btnUID = v.findViewById(R.id.MbtnUploadUID);
            Button btnBirth = v.findViewById(R.id.MbtnUploadBirth);
            Button btnElect = v.findViewById(R.id.MbtnUploadElectricity);
            Button btnProof = v.findViewById(R.id.MbtnUploadResidence);
            Button btnGroom=v.findViewById(R.id.MbtnUploadGroom);
            Button btnBride=v.findViewById(R.id.MbtnUploadBride);
            // XML madhe ID Residence dila aahes
            Button btnSubmit = v.findViewById(R.id.btnSubmitMarriage);

            // Image Picker Listeners
            btnUID.setOnClickListener(view -> pickImage("MARRIAGE_UID"));
            btnBirth.setOnClickListener(view -> pickImage("MARRIAGE_BIRTH"));
            btnElect.setOnClickListener(view -> pickImage("MARRIAGE_ELECT"));
            btnProof.setOnClickListener(view -> pickImage("MARRIAGE_PROOF"));
            btnGroom.setOnClickListener(view -> pickImage("MARRIAGE_GROOM"));
            btnBride.setOnClickListener(view -> pickImage("MARRIAGE_BRIDE"));


            // Validation & Submit
            btnSubmit.setOnClickListener(view -> {
                String name = etName.getText().toString().trim();
                String bride = etbride.getText().toString().trim();
                String village = etVillage.getText().toString().trim();
                String taluka = etTaluka.getText().toString().trim();
                String dist = etDist.getText().toString().trim();
                String[] Marriagedocname = {"Aadhaar Card (UID)", "Birth Certificate", "Electricity Bill", "Marriage Proof","Groom photo","Bride photo"};

                if (name.isEmpty() ||bride.isEmpty()|| village.isEmpty() || taluka.isEmpty() || dist.isEmpty()) {
                    Toast.makeText(getContext(), "Krupaya sagle details bhara!", Toast.LENGTH_SHORT).show();
                } else if (uriMarriageUID == null || uriMarriageBirth == null || uriMarriageElectricity == null || uriMarriageProof == null || uriMarriageGroom == null || uriMarriageBride == null ) {
                    Toast.makeText(getContext(), "Sagle documents upload kara!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Marriage Certificate arj sadar jhala!", Toast.LENGTH_LONG).show();
                    saveApplicationToDB("Marriage Certificate", name, village, taluka, dist,Marriagedocname, uriMarriageUID, uriMarriageBirth, uriMarriageElectricity, uriMarriageProof,uriMarriageGroom,uriMarriageBride);
                    dialog.dismiss();
                }
            });

            dialog.setContentView(v);
            dialog.show();
        }

        private void openNclForm() {
            BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
            // तुझ्या NCL XML लेआउटचे नाव इथे टाक
            View v = getLayoutInflater().inflate(R.layout.dialog_non_creamy_form, null);

            // EditText शोधणे
            TextInputEditText etName = v.findViewById(R.id.enFullName);
            TextInputEditText etVillage = v.findViewById(R.id.enVillage);
            TextInputEditText etTaluka = v.findViewById(R.id.enTaluka);
            TextInputEditText etDist = v.findViewById(R.id.enDistrict);

            // Buttons शोधणे
            Button btnUID = v.findViewById(R.id.NbtnUploadUID);
            Button btnPan = v.findViewById(R.id.NbtnUploadpan);
            Button btnIncome = v.findViewById(R.id.NbtnUploadIncome);
            Button btnCaste = v.findViewById(R.id.NbtnUploadCaste);
            Button btnSubmit = v.findViewById(R.id.btnSubmitnon_creamye);

            // Image Picker Listeners
            btnUID.setOnClickListener(view -> pickImage("NCL_UID"));
            btnPan.setOnClickListener(view -> pickImage("NCL_PAN"));
            btnIncome.setOnClickListener(view -> pickImage("NCL_INCOME"));
            btnCaste.setOnClickListener(view -> pickImage("NCL_CASTE"));

            // Validation & Submit
            btnSubmit.setOnClickListener(view -> {
                String name = etName.getText().toString().trim();
                String village = etVillage.getText().toString().trim();
                String taluka = etTaluka.getText().toString().trim();
                String dist = etDist.getText().toString().trim();
                String[] ncldocname = {"Aadhaar Card (UID)", "PAN Card", "Income proof", "Proof of caste"};

                if (name.isEmpty() || village.isEmpty() || taluka.isEmpty() || dist.isEmpty()) {
                    Toast.makeText(getContext(), "कृपया सर्व माहिती अचूक भरा!", Toast.LENGTH_SHORT).show();
                } else if (uriNclUID == null || uriNclPan == null || uriNclIncome == null || uriNclCaste == null) {
                    Toast.makeText(getContext(), "कृपया सर्व कागदपत्रे जोडा!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Non-Creamy Layer अर्ज यशस्वीरित्या सादर झाला!", Toast.LENGTH_LONG).show();
                    saveApplicationToDB("Non-Creamy Certificate", name, village, taluka, dist,ncldocname, uriNclUID, uriNclPan, uriNclIncome, uriNclCaste);
                    dialog.dismiss();
                    // डेटा सेव्ह करण्याचे लॉजिक इथे येईल
                }
            });

            dialog.setContentView(v);
            dialog.show();
        }

        private void openResidentForm() {
            BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
            // तुझ्या Resident XML लेआउटचे नाव इथे टाक
            View v = getLayoutInflater().inflate(R.layout.dialog_residence_form, null);

            // EditText शोधणे (IDs: eRFullName, eRVillage, eRTaluka, eRDistrict)
            TextInputEditText etName = v.findViewById(R.id.eRFullName);
            TextInputEditText etVillage = v.findViewById(R.id.eRVillage);
            TextInputEditText etTaluka = v.findViewById(R.id.eRTaluka);
            TextInputEditText etDist = v.findViewById(R.id.eRDistrict);

            // Buttons शोधणे
            Button btnUID = v.findViewById(R.id.RbtnUploadUID);
            Button btnPan = v.findViewById(R.id.RbtnUploadpan);
            Button btnRent = v.findViewById(R.id.RbtnUploadrent);
            Button btnSubmit = v.findViewById(R.id.btnSubmitResident);

            // Image Picker Listeners
            btnUID.setOnClickListener(view -> pickImage("RESI_UID"));
            btnPan.setOnClickListener(view -> pickImage("RESI_PAN"));
            btnRent.setOnClickListener(view -> pickImage("RESI_RENT"));

            // Validation & Submit
            btnSubmit.setOnClickListener(view -> {
                String name = etName.getText().toString().trim();
                String village = etVillage.getText().toString().trim();
                String taluka = etTaluka.getText().toString().trim();
                String dist = etDist.getText().toString().trim();
                String[] residencedocname = {"Aadhaar Card (UID)", "PAN Card", "Rent agreement"};

                if (name.isEmpty() || village.isEmpty() || taluka.isEmpty() || dist.isEmpty()) {
                    Toast.makeText(getContext(), "कृपया सर्व माहिती भरा!", Toast.LENGTH_SHORT).show();
                } else if (uriResiUID == null || uriResiPan == null || uriResiRent == null) {
                    Toast.makeText(getContext(), "कृपया सर्व कागदपत्रे अपलोड करा!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "रहिवासी दाखला अर्ज यशस्वीरित्या सादर झाला!", Toast.LENGTH_LONG).show();
                    saveApplicationToDB("Resident Certificate", name, village, taluka, dist,residencedocname, uriResiUID, uriResiPan, uriResiRent);
                    dialog.dismiss();
                    // पुढचे Firebase लॉजिक इथे येईल
                }
            });

            dialog.setContentView(v);
            dialog.show();
        }
        private void openSmallFamilyForm() {
            BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
            View v = getLayoutInflater().inflate(R.layout.dialog_small_family, null);

            // EditText शोधणे
            TextInputEditText etName = v.findViewById(R.id.esFFullName);
            TextInputEditText etVillage = v.findViewById(R.id.esFVillage);
            TextInputEditText etTaluka = v.findViewById(R.id.esFTaluka);
            TextInputEditText etDist = v.findViewById(R.id.esFDistrict);

            // Buttons शोधणे
            Button btnUID = v.findViewById(R.id.sFbtnUploadUID);
            Button btnBirth = v.findViewById(R.id.sFbtnUploadpan); // तुझ्या XML मध्ये ID 'pan' आहे पण तो Birth साठी आहे
            Button btnRation = v.findViewById(R.id.sFbtnUploadrent); // तुझ्या XML मध्ये ID 'rent' आहे पण तो Ration साठी आहे
            Button btnAffidavit = v.findViewById(R.id.sFbtnUploadAffidavit);
            Button btnSubmit = v.findViewById(R.id.btnSubmitsmallfamily);

            // Image Picker Listeners
            btnUID.setOnClickListener(view -> pickImage("SF_UID"));
            btnBirth.setOnClickListener(view -> pickImage("SF_BIRTH"));
            btnRation.setOnClickListener(view -> pickImage("SF_RATION"));
            btnAffidavit.setOnClickListener(view -> pickImage("SF_AFFIDAVIT"));

            // Validation & Submit
            btnSubmit.setOnClickListener(view -> {
                String name = etName.getText().toString().trim();
                String village = etVillage.getText().toString().trim();
                String taluka = etTaluka.getText().toString().trim();
                String dist = etDist.getText().toString().trim();

                String[] sfDocs = {"Aadhaar Card", "Birth Certificate", "Ration Card", "Affidavit"};

                if (name.isEmpty() || village.isEmpty() || taluka.isEmpty() || dist.isEmpty()) {
                    Toast.makeText(getContext(), "कृपया सर्व माहिती भरा!", Toast.LENGTH_SHORT).show();
                } else if (uriSF_UID == null || uriSF_Birth == null || uriSF_Ration == null || uriSF_Affidavit == null) {
                    Toast.makeText(getContext(), "कृपया सर्व कागदपत्रे जोडा!", Toast.LENGTH_SHORT).show();
                } else {
                    // तुझी डेटाबेस मेथड इथून कॉल कर
                    saveApplicationToDB("Small Family Certificate", name, village, taluka, dist, sfDocs,
                            uriSF_UID, uriSF_Birth, uriSF_Ration, uriSF_Affidavit);

                    Toast.makeText(getContext(), "छोटा कुटुंब प्रमाणपत्र अर्ज यशस्वी!", Toast.LENGTH_LONG).show();
                    dialog.dismiss();
                }
            });

            dialog.setContentView(v);
            dialog.show();
        }
        private void openUnemployedForm() {
            BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
            View v = getLayoutInflater().inflate(R.layout.dialog_unemployment, null);

            // EditText शोधणे
            TextInputEditText etName = v.findViewById(R.id.eUeFullName);
            TextInputEditText etVillage = v.findViewById(R.id.eUeVillage);
            TextInputEditText etTaluka = v.findViewById(R.id.eUeTaluka);
            TextInputEditText etDist = v.findViewById(R.id.eUeDistrict);

            // Buttons शोधणे
            Button btnUID = v.findViewById(R.id.UebtnUploadUID);
            Button btnEdu = v.findViewById(R.id.UebtnUploadpan);   // XML ID 'pan' Educational साठी
            Button btnResi = v.findViewById(R.id.UebtnUploadrent); // XML ID 'rent' Residence साठी
            Button btnAffidavit = v.findViewById(R.id.UebtnUploadAffidavit);
            Button btnSubmit = v.findViewById(R.id.btnSubmitunemployee);

            // Image Picker Listeners
            btnUID.setOnClickListener(view -> pickImage("UNEMP_UID"));
            btnEdu.setOnClickListener(view -> pickImage("UNEMP_EDU"));
            btnResi.setOnClickListener(view -> pickImage("UNEMP_RESI"));
            btnAffidavit.setOnClickListener(view -> pickImage("UNEMP_AFFIDAVIT"));

            // Validation & Submit
            btnSubmit.setOnClickListener(view -> {
                String name = etName.getText().toString().trim();
                String village = etVillage.getText().toString().trim();
                String taluka = etTaluka.getText().toString().trim();
                String dist = etDist.getText().toString().trim();

                String[] unempDocs = {"Aadhaar Card", "Educational Evidence", "Residence Certificate", "Affidavit"};

                if (name.isEmpty() || village.isEmpty() || taluka.isEmpty() || dist.isEmpty()) {
                    Toast.makeText(getContext(), "कृपया सर्व माहिती भरा!", Toast.LENGTH_SHORT).show();
                } else if (uriUnemp_UID == null || uriUnemp_Edu == null || uriUnemp_Resi == null || uriUnemp_Affidavit == null) {
                    Toast.makeText(getContext(), "कृपया सर्व कागदपत्रे जोडा!", Toast.LENGTH_SHORT).show();
                } else {
                    // डेटाबेस मेथड कॉल
                    saveApplicationToDB("Unemployed Certificate", name, village, taluka, dist, unempDocs,
                            uriUnemp_UID, uriUnemp_Edu, uriUnemp_Resi, uriUnemp_Affidavit);

                    Toast.makeText(getContext(), "बेरोजगारी प्रमाणपत्र अर्ज यशस्वी!", Toast.LENGTH_LONG).show();
                    dialog.dismiss();
                }
            });

            dialog.setContentView(v);
            dialog.show();
        }
        private void pickImage(String type) {
            currentDocType = type;
            ImagePicker.with(this)
                    .crop()
                    .compress(1024)
                    .maxResultSize(1080, 1080)
                    .createIntent(intent -> {
                        imagePickerLauncher.launch(intent);
                        return null;
                    });
        }

        private void handleImageResult(Uri uri) {
            switch (currentDocType) {
                // Domicile Cases
                case "UID":
                    uriUID = uri;
                    break;
                case "BIRTH":
                    uriBirth = uri;
                    break;
                case "LC":
                    uriLC = uri;
                    break;
                case "RESIDENCE":
                    uriResidence = uri;
                    break;

                // Caste Cases (Navin add kelele)
                case "CASTE_AADHAR":
                    uriCasteAadhar = uri;
                    break;
                case "CASTE_PAN":
                    uriCastePan = uri;
                    break;
                case "CASTE_AFFIDAVIT":
                    uriCasteAffidavit = uri;
                    break;
                case "CASTE_FATHER":
                    uriCasteFather = uri;
                    break;

                // Death Cases
                case "DEATH_AADHAR":
                    uriDeathAadhar = uri;
                    break;
                case "DEATH_MEDICAL":
                    uriDeathMedical = uri;
                    break;

                // income Cases
                case "INCOME_AADHAR":
                    uriIncomeAadhar = uri;
                    break;
                case "INCOME_PAN":
                    uriIncomePan = uri;
                    break;
                case "INCOME_BIRTH":
                    uriIncomeBirth = uri;
                    break;
                case "INCOME_SALARY":
                    uriIncomeSalary = uri;
                    break;

                // Marriage Cases
                case "MARRIAGE_UID":
                    uriMarriageUID = uri;
                    break;
                case "MARRIAGE_BIRTH":
                    uriMarriageBirth = uri;
                    break;
                case "MARRIAGE_ELECT":
                    uriMarriageElectricity = uri;
                    break;
                case "MARRIAGE_PROOF":
                    uriMarriageProof = uri;
                    break;
                    case "MARRIAGE_GROOM":
                    uriMarriageGroom = uri;
                    break;
                case "MARRIAGE_BRIDE":
                    uriMarriageBride = uri;
                    break;

                // Non-Cremanly Cases
                case "NCL_UID":
                    uriNclUID = uri;
                    break;
                case "NCL_PAN":
                    uriNclPan = uri;
                    break;
                case "NCL_INCOME":
                    uriNclIncome = uri;
                    break;
                case "NCL_CASTE":
                    uriNclCaste = uri;
                    break;
                // residece Cases
                case "RESI_UID":
                    uriResiUID = uri;
                    break;
                case "RESI_PAN":
                    uriResiPan = uri;
                    break;
                case "RESI_RENT":
                    uriResiRent = uri;
                    break;
                // small family Cases
                case "SF_UID":
                    uriSF_UID = uri;
                    break;
                case "SF_BIRTH":
                    uriSF_Birth = uri;
                    break;
                case "SF_RATION":
                    uriSF_Ration = uri;
                    break;
                case "SF_AFFIDAVIT":
                    uriSF_Affidavit = uri;
                    break;
                case "UNEMP_UID":
                    uriUnemp_UID = uri;
                    break;
                case "UNEMP_EDU":
                    uriUnemp_Edu = uri;
                    break;
                case "UNEMP_RESI":
                    uriUnemp_Resi = uri;
                    break;
                case "UNEMP_AFFIDAVIT":
                    uriUnemp_Affidavit = uri;
                    break;
            }
            Toast.makeText(getContext(), currentDocType + " Upload jhale!", Toast.LENGTH_SHORT).show();
        }

        // Method signature मध्ये String[] docNames ॲड करा
        private void saveApplicationToDB(String serviceType, String fullName, String village, String taluka, String district, String[] docNames, Uri... docUris) {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();

            values.put("user_name", loggeduser);
            values.put("provider_id", ServiceProvider);
            values.put("service_type", serviceType);
            values.put("full_name", fullName);
            values.put("village", village);
            values.put("taluka", taluka);
            values.put("district", district);
            values.put("status", "Pending");
            values.put("applied_at", java.text.DateFormat.getDateTimeInstance().format(new java.util.Date()));
            long appId = db.insert("certificates", null, values);

            if (appId != -1) {
                for (int i = 0; i < docUris.length; i++) {
                    if (docUris[i] != null) {
                        ContentValues docValues = new ContentValues();
                        docValues.put("app_ref_id", appId);

                        // बदल इथे आहे: "Doc_" ऐवजी आपण पाठवलेली नावे वापरा
                        String name = (docNames != null && i < docNames.length) ? docNames[i] : "Document " + (i + 1);
                        docValues.put("doc_name", name);

                        docValues.put("file_path", docUris[i].toString());
                        db.insert("documents", null, docValues);
                    }
                }
                Toast.makeText(getContext(), serviceType + " अर्ज यशस्वीरित्या सेव्ह झाला!", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(getContext(), "Error: डेटा सेव्ह होऊ शकला नाही", Toast.LENGTH_SHORT).show();
            }
        }
    }
