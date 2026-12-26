package com.example.studio.rig

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Rect
import com.example.studio.model.BodyBuild
import com.example.studio.model.BoneId
import com.example.studio.model.CharacterCategory
import com.example.studio.model.CharacterOutfit
import com.example.studio.model.CharacterRigStyle
import com.example.studio.model.HairStyle
import com.example.studio.model.SpritePartCrop
import com.example.studio.model.SpriteSlot
import java.io.File

data class BuiltInCharacterPreset(
  val id: String,
  val name: String,
  val roleTag: String,
  val isProfessional: Boolean,
  val category: CharacterCategory = if (isProfessional) CharacterCategory.ROLES else CharacterCategory.VILLAGE,
  val style: CharacterRigStyle,
)

object CharacterPresetCatalog {
  private val allBuiltInPresets: List<BuiltInCharacterPreset> = listOf(
    // ===== 10 Devi-Devta & Sacred Figures (Multi-Faith) =====
    BuiltInCharacterPreset(
      id = "shri_ram", name = "Shri Ram", roleTag = "Devi-Devta", isProfessional = false, category = CharacterCategory.DEVI_DEVTA,
      style = CharacterRigStyle(
        presetId = "shri_ram", skinColorHex = 0xFF7DD3FC, shirtColorHex = 0xFFEA580C,
        pantsColorHex = 0xFFFACC15, hairColorHex = 0xFFFACC15, accentColorHex = 0xFFEA580C,
        hairStyle = HairStyle.CROWN_RAJA, outfit = CharacterOutfit.PUJARI_ANGAVASTRAM,
        bodyBuild = BodyBuild.MUSCULAR, hasTilak = true, hasHalo = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "shri_krishna", name = "Shri Krishna", roleTag = "Devi-Devta", isProfessional = false, category = CharacterCategory.DEVI_DEVTA,
      style = CharacterRigStyle(
        presetId = "shri_krishna", skinColorHex = 0xFF38BDF8, shirtColorHex = 0xFFFACC15,
        pantsColorHex = 0xFFFDE047, hairColorHex = 0xFFFACC15, accentColorHex = 0xFF10B981,
        hairStyle = HairStyle.CROWN_RAJA, outfit = CharacterOutfit.RAJA_ROYAL,
        hasTilak = true, hasHalo = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "shiv_ji", name = "Shiv Ji", roleTag = "Devi-Devta", isProfessional = false, category = CharacterCategory.DEVI_DEVTA,
      style = CharacterRigStyle(
        presetId = "shiv_ji", skinColorHex = 0xFFBAE6FD, shirtColorHex = 0xFFEA580C,
        pantsColorHex = 0xFF9A3412, hairColorHex = 0xFF1C1917, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.BRAID_BUN, outfit = CharacterOutfit.SADHU_SAFFRON,
        bodyBuild = BodyBuild.MUSCULAR, hasTilak = true, hasHalo = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "hanuman_ji", name = "Hanuman Ji", roleTag = "Devi-Devta", isProfessional = false, category = CharacterCategory.DEVI_DEVTA,
      style = CharacterRigStyle(
        presetId = "hanuman_ji", skinColorHex = 0xFFFB923C, shirtColorHex = 0xFFEA580C,
        pantsColorHex = 0xFFFACC15, hairColorHex = 0xFFFACC15, accentColorHex = 0xFFEA580C,
        hairStyle = HairStyle.CROWN_RAJA, outfit = CharacterOutfit.PUJARI_ANGAVASTRAM,
        bodyBuild = BodyBuild.MUSCULAR, hasTilak = true, hasHalo = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "maa_durga", name = "Maa Durga", roleTag = "Devi-Devta", isProfessional = false, category = CharacterCategory.DEVI_DEVTA,
      style = CharacterRigStyle(
        presetId = "maa_durga", skinColorHex = 0xFFFDE68A, shirtColorHex = 0xFFDC2626,
        pantsColorHex = 0xFF991B1B, hairColorHex = 0xFFFACC15, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.CROWN_RAJA, outfit = CharacterOutfit.SAREE_TRADITIONAL,
        bodyBuild = BodyBuild.SLIM, hasBindi = true, hasHalo = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "ganesh_ji", name = "Ganesh Ji", roleTag = "Devi-Devta", isProfessional = false, category = CharacterCategory.DEVI_DEVTA,
      style = CharacterRigStyle(
        presetId = "ganesh_ji", skinColorHex = 0xFFFDBA74, shirtColorHex = 0xFFDC2626,
        pantsColorHex = 0xFFFACC15, hairColorHex = 0xFFFACC15, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.CROWN_RAJA, outfit = CharacterOutfit.KURTA_DHOTI,
        bodyBuild = BodyBuild.HEAVY, hasTilak = true, hasHalo = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "gautam_buddha", name = "Gautam Buddha", roleTag = "Devi-Devta", isProfessional = false, category = CharacterCategory.DEVI_DEVTA,
      style = CharacterRigStyle(
        presetId = "gautam_buddha", skinColorHex = 0xFFE8B48E, shirtColorHex = 0xFFEA580C,
        pantsColorHex = 0xFFC2410C, hairColorHex = 0xFF18181B, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.BRAID_BUN, outfit = CharacterOutfit.SADHU_SAFFRON,
        hasHalo = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "guru_sant", name = "Guru / Sant Ji", roleTag = "Devi-Devta", isProfessional = false, category = CharacterCategory.DEVI_DEVTA,
      style = CharacterRigStyle(
        presetId = "guru_sant", skinColorHex = 0xFFE6B28D, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFE2E8F0, hairColorHex = 0xFFF59E0B, accentColorHex = 0xFFF8FAFC,
        hairStyle = HairStyle.TURBAN_PAGRI, outfit = CharacterOutfit.RAJA_ROYAL,
        hasBeard = true, hasMoustache = true, hasHalo = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "jesus_sant", name = "Jesus / Sant", roleTag = "Devi-Devta", isProfessional = false, category = CharacterCategory.DEVI_DEVTA,
      style = CharacterRigStyle(
        presetId = "jesus_sant", skinColorHex = 0xFFF0C09B, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFE2E8F0, hairColorHex = 0xFF451A03, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.LONG_WAVY, outfit = CharacterOutfit.SADHU_SAFFRON,
        hasBeard = true, hasMoustache = true, hasHalo = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "sufi_pir", name = "Sufi Pir Baba", roleTag = "Devi-Devta", isProfessional = false, category = CharacterCategory.DEVI_DEVTA,
      style = CharacterRigStyle(
        presetId = "sufi_pir", skinColorHex = 0xFFE2AB83, shirtColorHex = 0xFF047857,
        pantsColorHex = 0xFFF8FAFC, hairColorHex = 0xFF10B981, accentColorHex = 0xFFF8FAFC,
        hairStyle = HairStyle.TURBAN_PAGRI, outfit = CharacterOutfit.KURTA_DHOTI,
        hasBeard = true, hasMoustache = true, hasHalo = true,
      ),
    ),

    // ===== 9 Political Leaders (Rajneta) =====
    BuiltInCharacterPreset(
      id = "leader_modi", name = "Modi Ji", roleTag = "PM / Leader", isProfessional = true, category = CharacterCategory.LEADERS,
      style = CharacterRigStyle(
        presetId = "leader_modi", skinColorHex = 0xFFE5B18B, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFF1F5F9, hairColorHex = 0xFFE2E8F0, accentColorHex = 0xFFEA580C,
        hairStyle = HairStyle.SILVER_ELDER, outfit = CharacterOutfit.NETAJI_JACKET,
        hasGlasses = true, hasBeard = true, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "leader_yogi", name = "Yogi Ji", roleTag = "CM / Leader", isProfessional = true, category = CharacterCategory.LEADERS,
      style = CharacterRigStyle(
        presetId = "leader_yogi", skinColorHex = 0xFFE2AA83, shirtColorHex = 0xFFEA580C,
        pantsColorHex = 0xFFC2410C, hairColorHex = 0xFF292524, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.BALD, outfit = CharacterOutfit.SADHU_SAFFRON,
        hasTilak = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "leader_rahul", name = "Rahul Gandhi", roleTag = "Leader", isProfessional = true, category = CharacterCategory.LEADERS,
      style = CharacterRigStyle(
        presetId = "leader_rahul", skinColorHex = 0xFFEBB894, shirtColorHex = 0xFFFFFFFF,
        pantsColorHex = 0xFFF8FAFC, hairColorHex = 0xFF1C1917, accentColorHex = 0xFF38BDF8,
        hairStyle = HairStyle.SHORT_CROP, outfit = CharacterOutfit.KURTA_DHOTI,
        hasBeard = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "leader_akhilesh", name = "Akhilesh Ji", roleTag = "Leader", isProfessional = true, category = CharacterCategory.LEADERS,
      style = CharacterRigStyle(
        presetId = "leader_akhilesh", skinColorHex = 0xFFE3AC84, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFE2E8F0, hairColorHex = 0xFFDC2626, accentColorHex = 0xFFF8FAFC,
        hairStyle = HairStyle.GANDHI_CAP, outfit = CharacterOutfit.NETAJI_JACKET,
      ),
    ),
    BuiltInCharacterPreset(
      id = "leader_mayawati", name = "Mayawati Ji", roleTag = "Leader", isProfessional = true, category = CharacterCategory.LEADERS,
      style = CharacterRigStyle(
        presetId = "leader_mayawati", skinColorHex = 0xFFD99E76, shirtColorHex = 0xFFEC4899,
        pantsColorHex = 0xFF1D4ED8, hairColorHex = 0xFF18181B, accentColorHex = 0xFF2563EB,
        hairStyle = HairStyle.SHORT_CROP, outfit = CharacterOutfit.SAREE_TRADITIONAL,
        bodyBuild = BodyBuild.HEAVY, hasBindi = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "leader_kejriwal", name = "Kejriwal Ji", roleTag = "Leader", isProfessional = true, category = CharacterCategory.LEADERS,
      style = CharacterRigStyle(
        presetId = "leader_kejriwal", skinColorHex = 0xFFE6B28D, shirtColorHex = 0xFF0EA5E9,
        pantsColorHex = 0xFF334155, hairColorHex = 0xFFF8FAFC, accentColorHex = 0xFF0EA5E9,
        hairStyle = HairStyle.GANDHI_CAP, outfit = CharacterOutfit.CASUAL,
        hasGlasses = true, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "leader_mamata", name = "Mamata Didi", roleTag = "Leader", isProfessional = true, category = CharacterCategory.LEADERS,
      style = CharacterRigStyle(
        presetId = "leader_mamata", skinColorHex = 0xFFE6B28D, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFE2E8F0, hairColorHex = 0xFF475569, accentColorHex = 0xFF2563EB,
        hairStyle = HairStyle.BRAID_BUN, outfit = CharacterOutfit.SAREE_TRADITIONAL,
        hasGlasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "leader_trump", name = "Donald Trump", roleTag = "US Leader", isProfessional = true, category = CharacterCategory.LEADERS,
      style = CharacterRigStyle(
        presetId = "leader_trump", skinColorHex = 0xFFFDBA74, shirtColorHex = 0xFF1E3A8A,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFFFACC15, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.TEACHER_FORMAL,
        bodyBuild = BodyBuild.HEAVY,
      ),
    ),

    // ===== Village, Professionals & Story Roles =====
    BuiltInCharacterPreset(
      id = "kisan", name = "Kisan", roleTag = "Farmer", isProfessional = true, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "kisan", skinColorHex = 0xFFD99E76, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFE2E8F0, hairColorHex = 0xFFDC2626, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.TURBAN_PAGRI, outfit = CharacterOutfit.GAMCHA_KURTA,
        bodyBuild = BodyBuild.MUSCULAR, hasMoustache = true, hasGamcha = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "doctor", name = "Doctor", roleTag = "Medical", isProfessional = true,
      style = CharacterRigStyle(
        presetId = "doctor", skinColorHex = 0xFFE6B28D, shirtColorHex = 0xFFFFFFFF,
        pantsColorHex = 0xFF1E3A5F, hairColorHex = 0xFF1E1B18, accentColorHex = 0xFF0EA5E9,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.DOCTOR_COAT, hasGlasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "nurse", name = "Nurse Didi", roleTag = "Medical", isProfessional = true,
      style = CharacterRigStyle(
        presetId = "nurse", skinColorHex = 0xFFEBB894, shirtColorHex = 0xFFF0FDFA,
        pantsColorHex = 0xFF0D9488, hairColorHex = 0xFF18181B, accentColorHex = 0xFFEF4444,
        hairStyle = HairStyle.BRAID_BUN, outfit = CharacterOutfit.NURSE_SCRUBS, bodyBuild = BodyBuild.SLIM, hasBindi = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "master", name = "Master Ji", roleTag = "Teacher", isProfessional = true,
      style = CharacterRigStyle(
        presetId = "master", skinColorHex = 0xFFDFAA83, shirtColorHex = 0xFFFEF3C7,
        pantsColorHex = 0xFF475569, hairColorHex = 0xFF292524, accentColorHex = 0xFF92400E,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.TEACHER_FORMAL, hasGlasses = true, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "madam_teacher", name = "Madam Teacher", roleTag = "Teacher", isProfessional = true,
      style = CharacterRigStyle(
        presetId = "madam_teacher", skinColorHex = 0xFFE9B48F, shirtColorHex = 0xFF0284C7,
        pantsColorHex = 0xFF0369A1, hairColorHex = 0xFF18181B, accentColorHex = 0xFFFDE047,
        hairStyle = HairStyle.BRAID_BUN, outfit = CharacterOutfit.SAREE_TRADITIONAL, hasGlasses = true, hasBindi = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "vakil", name = "Vakil", roleTag = "Lawyer", isProfessional = true,
      style = CharacterRigStyle(
        presetId = "vakil", skinColorHex = 0xFFE4AD85, shirtColorHex = 0xFF111827,
        pantsColorHex = 0xFF1F2937, hairColorHex = 0xFF18181B, accentColorHex = 0xFFFFFFFF,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.VAKIL_COAT,
      ),
    ),
    BuiltInCharacterPreset(
      id = "judge", name = "Judge", roleTag = "Magistrate", isProfessional = true,
      style = CharacterRigStyle(
        presetId = "judge", skinColorHex = 0xFFD9A37C, shirtColorHex = 0xFF0F172A,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFFE2E8F0, accentColorHex = 0xFFB91C1C,
        hairStyle = HairStyle.SILVER_ELDER, outfit = CharacterOutfit.JUDGE_ROBE,
        bodyBuild = BodyBuild.HEAVY, hasGlasses = true, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "daroga", name = "Police Daroga", roleTag = "Inspector", isProfessional = true,
      style = CharacterRigStyle(
        presetId = "daroga", skinColorHex = 0xFFD89D75, shirtColorHex = 0xFFA17238,
        pantsColorHex = 0xFF855825, hairColorHex = 0xFFA17238, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.POLICE_CAP, outfit = CharacterOutfit.POLICE_DAROGA,
        bodyBuild = BodyBuild.MUSCULAR, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "sipahi", name = "Police Sipahi", roleTag = "Constable", isProfessional = true,
      style = CharacterRigStyle(
        presetId = "sipahi", skinColorHex = 0xFFDC9F77, shirtColorHex = 0xFF9C6D34,
        pantsColorHex = 0xFF785122, hairColorHex = 0xFF9C6D34, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.POLICE_CAP, outfit = CharacterOutfit.POLICE_SIPAHI,
      ),
    ),
    BuiltInCharacterPreset(
      id = "fauji", name = "Army Fauji", roleTag = "Soldier", isProfessional = true,
      style = CharacterRigStyle(
        presetId = "fauji", skinColorHex = 0xFFD69A72, shirtColorHex = 0xFF3F6212,
        pantsColorHex = 0xFF365314, hairColorHex = 0xFF3F6212, accentColorHex = 0xFF84CC16,
        hairStyle = HairStyle.ARMY_HELMET, outfit = CharacterOutfit.FAUJI_CAMO,
        bodyBuild = BodyBuild.MUSCULAR, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "traffic_police", name = "Traffic Police", roleTag = "Traffic", isProfessional = true,
      style = CharacterRigStyle(
        presetId = "traffic_police", skinColorHex = 0xFFDFAA83, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF1E3A8A, hairColorHex = 0xFFF8FAFC, accentColorHex = 0xFF38BDF8,
        hairStyle = HairStyle.POLICE_CAP, outfit = CharacterOutfit.DRIVER_UNIFORM, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "firefighter", name = "Fireman", roleTag = "Rescue", isProfessional = true,
      style = CharacterRigStyle(
        presetId = "firefighter", skinColorHex = 0xFFD89D75, shirtColorHex = 0xFFDC2626,
        pantsColorHex = 0xFF991B1B, hairColorHex = 0xFFDC2626, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.ARMY_HELMET, outfit = CharacterOutfit.WORKER_VEST, bodyBuild = BodyBuild.MUSCULAR,
      ),
    ),
    BuiltInCharacterPreset(
      id = "netaji", name = "Netaji / Sarpanch", roleTag = "Leader", isProfessional = true, category = CharacterCategory.LEADERS,
      style = CharacterRigStyle(
        presetId = "netaji", skinColorHex = 0xFFE3AC84, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFE2E8F0, hairColorHex = 0xFFF8FAFC, accentColorHex = 0xFFD97706,
        hairStyle = HairStyle.GANDHI_CAP, outfit = CharacterOutfit.NETAJI_JACKET,
        bodyBuild = BodyBuild.HEAVY, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dukandar", name = "Dukandar", roleTag = "Shopkeeper", isProfessional = true,
      style = CharacterRigStyle(
        presetId = "dukandar", skinColorHex = 0xFFE0A780, shirtColorHex = 0xFF0EA5E9,
        pantsColorHex = 0xFF334155, hairColorHex = 0xFF292524, accentColorHex = 0xFFF59E0B,
        hairStyle = HairStyle.SHORT_CROP, outfit = CharacterOutfit.DUKANDAR_APRON,
        bodyBuild = BodyBuild.HEAVY, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "halwai", name = "Halwai / Chef", roleTag = "Cooking", isProfessional = true, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "halwai", skinColorHex = 0xFFE5AD86, shirtColorHex = 0xFFFFFFFF,
        pantsColorHex = 0xFF334155, hairColorHex = 0xFFF8FAFC, accentColorHex = 0xFFEA580C,
        hairStyle = HairStyle.GANDHI_CAP, outfit = CharacterOutfit.CHEF_APRON,
        bodyBuild = BodyBuild.HEAVY, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "mechanic", name = "Mechanic", roleTag = "Garage", isProfessional = true,
      style = CharacterRigStyle(
        presetId = "mechanic", skinColorHex = 0xFFD69A72, shirtColorHex = 0xFF1D4ED8,
        pantsColorHex = 0xFF1E3A8A, hairColorHex = 0xFF1C1917, accentColorHex = 0xFFF97316,
        hairStyle = HairStyle.SHORT_CROP, outfit = CharacterOutfit.MECHANIC_DUNGAREE,
      ),
    ),
    BuiltInCharacterPreset(
      id = "driver", name = "Driver", roleTag = "Transport", isProfessional = true,
      style = CharacterRigStyle(
        presetId = "driver", skinColorHex = 0xFFD59B73, shirtColorHex = 0xFF64748B,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFF1C1917, accentColorHex = 0xFF38BDF8,
        hairStyle = HairStyle.SHORT_CROP, outfit = CharacterOutfit.DRIVER_UNIFORM, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "pandit", name = "Pandit Ji", roleTag = "Pujari", isProfessional = true, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "pandit", skinColorHex = 0xFFE8B590, shirtColorHex = 0xFFFFFBEB,
        pantsColorHex = 0xFFFDE68A, hairColorHex = 0xFF292524, accentColorHex = 0xFFEA580C,
        hairStyle = HairStyle.SHIKHA_BALD, outfit = CharacterOutfit.PUJARI_ANGAVASTRAM, hasTilak = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "postman", name = "Postman Dakiya", roleTag = "Post", isProfessional = true, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "postman", skinColorHex = 0xFFDFA982, shirtColorHex = 0xFF92400E,
        pantsColorHex = 0xFF78350F, hairColorHex = 0xFF92400E, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.GANDHI_CAP, outfit = CharacterOutfit.DRIVER_UNIFORM, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "chaukidar", name = "Watchman", roleTag = "Security", isProfessional = true, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "chaukidar", skinColorHex = 0xFFD2966E, shirtColorHex = 0xFF1E3A8A,
        pantsColorHex = 0xFF0F172A, hairColorHex = 0xFF1E3A8A, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.TURBAN_PAGRI, outfit = CharacterOutfit.POLICE_SIPAHI, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "sabziwala", name = "Sabziwala", roleTag = "Vendor", isProfessional = true, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "sabziwala", skinColorHex = 0xFFD99E76, shirtColorHex = 0xFF15803D,
        pantsColorHex = 0xFFF1F5F9, hairColorHex = 0xFF1C1917, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.SHORT_CROP, outfit = CharacterOutfit.GAMCHA_KURTA, hasMoustache = true, hasGamcha = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "doodhwala", name = "Doodhwala", roleTag = "Milkman", isProfessional = true, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "doodhwala", skinColorHex = 0xFFE0A780, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF0284C7, hairColorHex = 0xFFF8FAFC, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.TURBAN_PAGRI, outfit = CharacterOutfit.VEST_LUNGI, hasGamcha = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "fisherman", name = "Machhuwara", roleTag = "Fisher", isProfessional = true,
      style = CharacterRigStyle(
        presetId = "fisherman", skinColorHex = 0xFFC68A62, shirtColorHex = 0xFF0E7490,
        pantsColorHex = 0xFF164E63, hairColorHex = 0xFFF59E0B, accentColorHex = 0xFF0E7490,
        hairStyle = HairStyle.REAL_GAMCHA_SAFA, outfit = CharacterOutfit.KURTA_DHOTI, bodyBuild = BodyBuild.SLIM,
      ),
    ),
    BuiltInCharacterPreset(
      id = "reporter", name = "TV Reporter", roleTag = "News", isProfessional = true,
      style = CharacterRigStyle(
        presetId = "reporter", skinColorHex = 0xFFE9B590, shirtColorHex = 0xFF7C3AED,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFF18181B, accentColorHex = 0xFFF43F5E,
        hairStyle = HairStyle.LONG_WAVY, outfit = CharacterOutfit.TEACHER_FORMAL, bodyBuild = BodyBuild.SLIM,
      ),
    ),
    BuiltInCharacterPreset(
      id = "carpenter", name = "Mistri / Mason", roleTag = "Builder", isProfessional = true,
      style = CharacterRigStyle(
        presetId = "carpenter", skinColorHex = 0xFFD69A72, shirtColorHex = 0xFFCA8A04,
        pantsColorHex = 0xFF475569, hairColorHex = 0xFF1C1917, accentColorHex = 0xFFF97316,
        hairStyle = HairStyle.SHORT_CROP, outfit = CharacterOutfit.WORKER_VEST, bodyBuild = BodyBuild.MUSCULAR,
      ),
    ),

    // ===== 25 Everyday, Family, Story & Youth Characters =====
    BuiltInCharacterPreset(
      id = "aadmi", name = "Gaon ka Aadmi", roleTag = "Villager", isProfessional = false, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "aadmi", skinColorHex = 0xFFDC9F77, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF15803D, hairColorHex = 0xFF1C1917, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.BALD_SIDE_TUFTS, outfit = CharacterOutfit.VEST_LUNGI, hasMoustache = true, hasGamcha = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "mahila", name = "Gaon ki Mahila", roleTag = "Village Woman", isProfessional = false, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "mahila", skinColorHex = 0xFFE5AD86, shirtColorHex = 0xFFE11D48,
        pantsColorHex = 0xFFBE123C, hairColorHex = 0xFF18181B, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.BRAID_BUN, outfit = CharacterOutfit.SAREE_TRADITIONAL, hasBindi = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "city_boy", name = "Rohan (City Boy)", roleTag = "Youth", isProfessional = false,
      style = CharacterRigStyle(
        presetId = "city_boy", skinColorHex = 0xFFE9B48F, shirtColorHex = 0xFF0EA5E9,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFF1C1917, accentColorHex = 0xFF22D3EE,
        hairStyle = HairStyle.MOHAWK_HERO, outfit = CharacterOutfit.CASUAL,
      ),
    ),
    BuiltInCharacterPreset(
      id = "city_girl", name = "Priya (City Girl)", roleTag = "Youth", isProfessional = false,
      style = CharacterRigStyle(
        presetId = "city_girl", skinColorHex = 0xFFEBB894, shirtColorHex = 0xFFEC4899,
        pantsColorHex = 0xFF334155, hairColorHex = 0xFF18181B, accentColorHex = 0xFFFDE047,
        hairStyle = HairStyle.LONG_WAVY, outfit = CharacterOutfit.CASUAL, bodyBuild = BodyBuild.SLIM,
      ),
    ),
    BuiltInCharacterPreset(
      id = "college_boy", name = "College Student", roleTag = "Student", isProfessional = false,
      style = CharacterRigStyle(
        presetId = "college_boy", skinColorHex = 0xFFE2AC85, shirtColorHex = 0xFFF43F5E,
        pantsColorHex = 0xFF1E3A8A, hairColorHex = 0xFF1C1917, accentColorHex = 0xFFFFFFFF,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.CASUAL, hasGlasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "ladka", name = "School Ladka", roleTag = "Boy", isProfessional = false,
      style = CharacterRigStyle(
        presetId = "ladka", skinColorHex = 0xFFEBB691, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF1E3A8A, hairColorHex = 0xFF1C1917, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.MESSY_KID, outfit = CharacterOutfit.SCHOOL_UNIFORM,
        bodyBuild = BodyBuild.KID, heightFactor = 0.62f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "ladki", name = "School Ladki", roleTag = "Girl", isProfessional = false,
      style = CharacterRigStyle(
        presetId = "ladki", skinColorHex = 0xFFEBB894, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF1E3A8A, hairColorHex = 0xFF18181B, accentColorHex = 0xFFF472B6,
        hairStyle = HairStyle.PONYTAIL, outfit = CharacterOutfit.SCHOOL_UNIFORM,
        bodyBuild = BodyBuild.KID, heightFactor = 0.60f, hasDressRibbon = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bachcha", name = "Chhota Chintu", roleTag = "Child Boy", isProfessional = false,
      style = CharacterRigStyle(
        presetId = "bachcha", skinColorHex = 0xFFF0C09B, shirtColorHex = 0xFFF59E0B,
        pantsColorHex = 0xFF0F766E, hairColorHex = 0xFF292524, accentColorHex = 0xFF22D3EE,
        hairStyle = HairStyle.MESSY_KID, outfit = CharacterOutfit.TSHIRT_SHORTS,
        bodyBuild = BodyBuild.KID, heightFactor = 0.58f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "chhoti", name = "Chhoti Munni", roleTag = "Child Girl", isProfessional = false,
      style = CharacterRigStyle(
        presetId = "chhoti", skinColorHex = 0xFFF1C29D, shirtColorHex = 0xFFEC4899,
        pantsColorHex = 0xFFBE185D, hairColorHex = 0xFF18181B, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.PONYTAIL, outfit = CharacterOutfit.FROCK_DRESS,
        bodyBuild = BodyBuild.KID, heightFactor = 0.56f, hasBindi = true, hasDressRibbon = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "buzurg", name = "Dada Ji", roleTag = "Elder Man", isProfessional = false,
      style = CharacterRigStyle(
        presetId = "buzurg", skinColorHex = 0xFFD9A37C, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFE2E8F0, hairColorHex = 0xFFE2E8F0, accentColorHex = 0xFF7C3AED,
        hairStyle = HairStyle.BALD_SIDE_TUFTS, outfit = CharacterOutfit.KURTA_DHOTI,
        hasGlasses = true, hasMoustache = true, hasWrinkles = true, hasWalkingStick = true, heightFactor = 0.94f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dadi", name = "Dadi Ji", roleTag = "Elder Woman", isProfessional = false,
      style = CharacterRigStyle(
        presetId = "dadi", skinColorHex = 0xFFE2AD87, shirtColorHex = 0xFFFDE68A,
        pantsColorHex = 0xFFF59E0B, hairColorHex = 0xFFE2E8F0, accentColorHex = 0xFFEA580C,
        hairStyle = HairStyle.BRAID_BUN, outfit = CharacterOutfit.SAREE_TRADITIONAL,
        bodyBuild = BodyBuild.SLIM, hasGlasses = true, hasBindi = true, hasWrinkles = true, hasWalkingStick = true, heightFactor = 0.92f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dulha", name = "Dulha (Groom)", roleTag = "Wedding", isProfessional = false,
      style = CharacterRigStyle(
        presetId = "dulha", skinColorHex = 0xFFE8B48E, shirtColorHex = 0xFFFEF3C7,
        pantsColorHex = 0xFFB91C1C, hairColorHex = 0xFFDC2626, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.SAFA_GROOM, outfit = CharacterOutfit.GROOM_SHERWANI, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dulhan", name = "Dulhan (Bride)", roleTag = "Wedding", isProfessional = false,
      style = CharacterRigStyle(
        presetId = "dulhan", skinColorHex = 0xFFECBC98, shirtColorHex = 0xFFDC2626,
        pantsColorHex = 0xFF991B1B, hairColorHex = 0xFFDC2626, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.HIJAB_DUPATTA, outfit = CharacterOutfit.BRIDE_LEHENGA,
        bodyBuild = BodyBuild.SLIM, hasBindi = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "raja", name = "Maharaja (King)", roleTag = "Royal", isProfessional = false,
      style = CharacterRigStyle(
        presetId = "raja", skinColorHex = 0xFFE4AD85, shirtColorHex = 0xFF7C3AED,
        pantsColorHex = 0xFFFACC15, hairColorHex = 0xFFFACC15, accentColorHex = 0xFF7C3AED,
        hairStyle = HairStyle.CROWN_RAJA, outfit = CharacterOutfit.RAJA_ROYAL,
        bodyBuild = BodyBuild.MUSCULAR, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "rani", name = "Maharani (Queen)", roleTag = "Royal", isProfessional = false,
      style = CharacterRigStyle(
        presetId = "rani", skinColorHex = 0xFFECBC98, shirtColorHex = 0xFFBE185D,
        pantsColorHex = 0xFFF59E0B, hairColorHex = 0xFFFACC15, accentColorHex = 0xFFBE185D,
        hairStyle = HairStyle.CROWN_RAJA, outfit = CharacterOutfit.BRIDE_LEHENGA,
        bodyBuild = BodyBuild.SLIM, hasBindi = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "jadugar", name = "Jadugar (Wizard)", roleTag = "Fantasy", isProfessional = false,
      style = CharacterRigStyle(
        presetId = "jadugar", skinColorHex = 0xFFE2AB83, shirtColorHex = 0xFF312E81,
        pantsColorHex = 0xFF1E1B4B, hairColorHex = 0xFF312E81, accentColorHex = 0xFF22D3EE,
        hairStyle = HairStyle.TURBAN_PAGRI, outfit = CharacterOutfit.JUDGE_ROBE, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "daku", name = "Daku Sardar", roleTag = "Villain", isProfessional = false,
      style = CharacterRigStyle(
        presetId = "daku", skinColorHex = 0xFFCC8E67, shirtColorHex = 0xFF3F3F46,
        pantsColorHex = 0xFF18181B, hairColorHex = 0xFFDC2626, accentColorHex = 0xFF18181B,
        hairStyle = HairStyle.TIED_HAIR, outfit = CharacterOutfit.DACOIT_VEST,
        bodyBuild = BodyBuild.MUSCULAR, hasMoustache = true, hasTilak = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "chor", name = "Chalak Chor", roleTag = "Thief", isProfessional = false,
      style = CharacterRigStyle(
        presetId = "chor", skinColorHex = 0xFFD69A72, shirtColorHex = 0xFF1F2937,
        pantsColorHex = 0xFF111827, hairColorHex = 0xFF18181B, accentColorHex = 0xFFF8FAFC,
        hairStyle = HairStyle.MESSY_TOUSLED, outfit = CharacterOutfit.CASUAL, bodyBuild = BodyBuild.SLIM,
      ),
    ),
    BuiltInCharacterPreset(
      id = "superhero", name = "Shakti Hero", roleTag = "Superhero", isProfessional = false,
      style = CharacterRigStyle(
        presetId = "superhero", skinColorHex = 0xFFE5AD86, shirtColorHex = 0xFF2563EB,
        pantsColorHex = 0xFFDC2626, hairColorHex = 0xFF1C1917, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.MOHAWK_HERO, outfit = CharacterOutfit.SUPERHERO_SUIT,
        bodyBuild = BodyBuild.MUSCULAR,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cricketer", name = "Cricket Player", roleTag = "Sports", isProfessional = false,
      style = CharacterRigStyle(
        presetId = "cricketer", skinColorHex = 0xFFE0A780, shirtColorHex = 0xFF0284C7,
        pantsColorHex = 0xFF0369A1, hairColorHex = 0xFF1C1917, accentColorHex = 0xFFF97316,
        hairStyle = HairStyle.SHORT_CROP, outfit = CharacterOutfit.SPORTS_JERSEY,
      ),
    ),
    BuiltInCharacterPreset(
      id = "tourist", name = "Tourist Bhai", roleTag = "Traveler", isProfessional = false,
      style = CharacterRigStyle(
        presetId = "tourist", skinColorHex = 0xFFF0C09B, shirtColorHex = 0xFF10B981,
        pantsColorHex = 0xFFD97706, hairColorHex = 0xFF78350F, accentColorHex = 0xFFFDE047,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.CASUAL, hasGlasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "musician", name = "Folk Singer", roleTag = "Artist", isProfessional = false,
      style = CharacterRigStyle(
        presetId = "musician", skinColorHex = 0xFFD99E76, shirtColorHex = 0xFFEA580C,
        pantsColorHex = 0xFFFEF3C7, hairColorHex = 0xFFEA580C, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.TURBAN_PAGRI, outfit = CharacterOutfit.KURTA_DHOTI, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "mazdoor", name = "Karmik Mazdoor", roleTag = "Worker", isProfessional = false, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "mazdoor", skinColorHex = 0xFFCD916A, shirtColorHex = 0xFF475569,
        pantsColorHex = 0xFF334155, hairColorHex = 0xFFF97316, accentColorHex = 0xFF475569,
        hairStyle = HairStyle.GANDHI_CAP, outfit = CharacterOutfit.WORKER_VEST,
      ),
    ),
    BuiltInCharacterPreset(
      id = "sadhu", name = "Sadhu Baba", roleTag = "Sage", isProfessional = false, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "sadhu", skinColorHex = 0xFFDFA982, shirtColorHex = 0xFFEA580C,
        pantsColorHex = 0xFFC2410C, hairColorHex = 0xFFE2E8F0, accentColorHex = 0xFFFDE047,
        hairStyle = HairStyle.BRAID_BUN, outfit = CharacterOutfit.SADHU_SAFFRON,
        hasMoustache = true, hasTilak = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "aunty", name = "Padosi Aunty", roleTag = "Neighbor", isProfessional = false,
      style = CharacterRigStyle(
        presetId = "aunty", skinColorHex = 0xFFE6B28D, shirtColorHex = 0xFF059669,
        pantsColorHex = 0xFF047857, hairColorHex = 0xFF292524, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.BRAID_BUN, outfit = CharacterOutfit.SAREE_TRADITIONAL,
        bodyBuild = BodyBuild.HEAVY, hasBindi = true,
      ),
    ),
  ) + ExpandedCharacterPresets.presets + CreaturePresetCatalog.presets + CuteCharacterPresets.presets + TribeCharacterPresets.presets + ChibiParkCharacterPresets.presets

  /**
   * Curated older-category preset IDs to keep the Create menu clean & fast.
   * PRIMITIVE_TRIBE (4) and CHIBI_PARK (8) are always kept 100% intact.
   * Total active built-in catalog: 66 characters (down from 267).
   */
  private val curatedLegacyIds: Set<String> = setOf(
    // Devi-Devta (6)
    "shri_ram", "shri_krishna", "shiv_ji", "hanuman_ji", "maa_durga", "ganesh_ji",
    // Village / Gaon (8)
    "kisan", "aadmi", "mahila", "ladka", "ladki", "buzurg", "dadi", "sadhu",
    // Roles / Jobs (8)
    "doctor", "master", "daroga", "driver", "dukandar", "fauji", "cool_boy_arjun", "cute_girl_ananya",
    // Leaders (4)
    "leader_modi", "leader_yogi", "leader_rahul", "leader_akhilesh",
    // Wild Animals (5)
    "wild_lion", "wild_elephant", "wild_monkey", "wild_deer", "wild_wolf",
    // Domestic Animals (5)
    "dom_cow", "dom_dog", "dom_goat", "dom_horse", "dom_cat",
    // Birds (5)
    "bird_peacock", "bird_parrot", "bird_eagle", "bird_crow", "bird_duck",
    // Insects (5)
    "bug_butterfly", "bug_ant", "bug_bee", "bug_spider", "bug_grasshopper",
    // Cute (8)
    "cute_carnival_jester", "cute_spiky_hero_kid", "cute_pizza_chef", "cute_green_surgeon",
    "cute_afro_denim_girl", "cute_trench_detective", "cute_straw_farmer", "cute_pink_winter_girl",
  )

  /** Active trimmed catalog shown in Create menu. Keeps Primitive Tribe & Chibi Park untouched. */
  val presets: List<BuiltInCharacterPreset> = allBuiltInPresets.filter { preset ->
    preset.category == CharacterCategory.PRIMITIVE_TRIBE ||
      preset.category == CharacterCategory.CHIBI_PARK ||
      preset.id in curatedLegacyIds
  }

  /** Resolves active presets first, falling back to hidden legacy presets so old projects still open safely. */
  fun byId(id: String): BuiltInCharacterPreset =
    presets.firstOrNull { it.id == id }
      ?: allBuiltInPresets.firstOrNull { it.id == id }
      ?: presets.first()

  /** Quick check if an ID belongs to a hidden retired legacy preset. */
  fun isRetiredLegacyId(id: String): Boolean =
    presets.none { it.id == id } && allBuiltInPresets.any { it.id == id }
}

data class SlicedSpriteRig(
  val bones: Map<BoneId, Bitmap>,
  val eyes: Bitmap?,
  val mouth: Bitmap?,
  val crops: Map<SpriteSlot, SpritePartCrop>,
  val fullBodyBitmap: Bitmap? = null,
  val hair: Bitmap? = null,
)

/**
 * Loads, trims transparent padding, and slices ChromaToons-style multi-part sprite sheets
 * OR loads single full-body cutout PNGs cleanly without scattered boxes.
 */
object CustomSpriteSheetCache {
  private val sourceCache = java.util.concurrent.ConcurrentHashMap<String, Bitmap>()
  private val rigCache = java.util.concurrent.ConcurrentHashMap<String, SlicedSpriteRig>()
  private val trimmedSingleCache = java.util.concurrent.ConcurrentHashMap<String, Bitmap>()

  fun defaultGrid4x4Crops(): List<SpritePartCrop> = listOf(
    SpritePartCrop(SpriteSlot.HEAD, 0.00f, 0.00f, 0.25f, 0.25f, 0.50f, 0.85f),
    SpritePartCrop(SpriteSlot.TORSO, 0.25f, 0.00f, 0.25f, 0.25f, 0.50f, 0.85f),
    SpritePartCrop(SpriteSlot.UPPER_ARM_L, 0.50f, 0.00f, 0.25f, 0.25f, 0.50f, 0.15f),
    SpritePartCrop(SpriteSlot.LOWER_ARM_L, 0.75f, 0.00f, 0.25f, 0.25f, 0.50f, 0.15f),
    SpritePartCrop(SpriteSlot.HAND_L, 0.00f, 0.25f, 0.25f, 0.25f, 0.50f, 0.20f),
    SpritePartCrop(SpriteSlot.UPPER_ARM_R, 0.25f, 0.25f, 0.25f, 0.25f, 0.50f, 0.15f),
    SpritePartCrop(SpriteSlot.LOWER_ARM_R, 0.50f, 0.25f, 0.25f, 0.25f, 0.50f, 0.15f),
    SpritePartCrop(SpriteSlot.HAND_R, 0.75f, 0.25f, 0.25f, 0.25f, 0.50f, 0.20f),
    SpritePartCrop(SpriteSlot.UPPER_LEG_L, 0.00f, 0.50f, 0.25f, 0.25f, 0.50f, 0.15f),
    SpritePartCrop(SpriteSlot.LOWER_LEG_L, 0.25f, 0.50f, 0.25f, 0.25f, 0.50f, 0.15f),
    SpritePartCrop(SpriteSlot.FOOT_L, 0.50f, 0.50f, 0.25f, 0.25f, 0.30f, 0.50f),
    SpritePartCrop(SpriteSlot.UPPER_LEG_R, 0.75f, 0.50f, 0.25f, 0.25f, 0.50f, 0.15f),
    SpritePartCrop(SpriteSlot.LOWER_LEG_R, 0.00f, 0.75f, 0.25f, 0.25f, 0.50f, 0.15f),
    SpritePartCrop(SpriteSlot.FOOT_R, 0.25f, 0.75f, 0.25f, 0.25f, 0.30f, 0.50f),
    SpritePartCrop(SpriteSlot.EYES, 0.50f, 0.75f, 0.25f, 0.25f, 0.50f, 0.50f),
    SpritePartCrop(SpriteSlot.MOUTH, 0.75f, 0.75f, 0.25f, 0.25f, 0.50f, 0.50f),
  )

  fun chromaGrid3x5Crops(): List<SpritePartCrop> = listOf(
    SpritePartCrop(SpriteSlot.HEAD, 0.00f, 0.00f, 0.33f, 0.20f, 0.50f, 0.85f),
    SpritePartCrop(SpriteSlot.EYES, 0.33f, 0.00f, 0.33f, 0.20f, 0.50f, 0.50f),
    SpritePartCrop(SpriteSlot.MOUTH, 0.66f, 0.00f, 0.34f, 0.20f, 0.50f, 0.50f),
    SpritePartCrop(SpriteSlot.TORSO, 0.00f, 0.20f, 0.33f, 0.20f, 0.50f, 0.85f),
    SpritePartCrop(SpriteSlot.UPPER_ARM_L, 0.33f, 0.20f, 0.33f, 0.20f, 0.50f, 0.15f),
    SpritePartCrop(SpriteSlot.LOWER_ARM_L, 0.66f, 0.20f, 0.34f, 0.20f, 0.50f, 0.15f),
    SpritePartCrop(SpriteSlot.HAND_L, 0.00f, 0.40f, 0.33f, 0.20f, 0.50f, 0.20f),
    SpritePartCrop(SpriteSlot.UPPER_ARM_R, 0.33f, 0.40f, 0.33f, 0.20f, 0.50f, 0.15f),
    SpritePartCrop(SpriteSlot.LOWER_ARM_R, 0.66f, 0.40f, 0.34f, 0.20f, 0.50f, 0.15f),
    SpritePartCrop(SpriteSlot.HAND_R, 0.00f, 0.60f, 0.33f, 0.20f, 0.50f, 0.20f),
    SpritePartCrop(SpriteSlot.UPPER_LEG_L, 0.33f, 0.60f, 0.33f, 0.20f, 0.50f, 0.15f),
    SpritePartCrop(SpriteSlot.LOWER_LEG_L, 0.66f, 0.60f, 0.34f, 0.20f, 0.50f, 0.15f),
    SpritePartCrop(SpriteSlot.FOOT_L, 0.00f, 0.80f, 0.25f, 0.20f, 0.30f, 0.50f),
    SpritePartCrop(SpriteSlot.UPPER_LEG_R, 0.25f, 0.80f, 0.25f, 0.20f, 0.50f, 0.15f),
    SpritePartCrop(SpriteSlot.LOWER_LEG_R, 0.50f, 0.80f, 0.25f, 0.20f, 0.50f, 0.15f),
    SpritePartCrop(SpriteSlot.FOOT_R, 0.75f, 0.80f, 0.25f, 0.20f, 0.30f, 0.50f),
  )

  fun loadSourceBitmap(path: String?): Bitmap? {
    if (path.isNullOrBlank()) return null
    sourceCache[path]?.let { return it }
    val file = File(path)
    if (!file.exists()) return null
    val bmp = BitmapFactory.decodeFile(file.absolutePath) ?: return null
    sourceCache[path] = bmp
    return bmp
  }

  /**
   * Trims outer empty transparent borders around a sprite region so limbs & torso align tightly.
   */
  fun trimTransparentBounds(src: Bitmap, minAlpha: Int = 12): Bitmap {
    val w = src.width
    val h = src.height
    if (w <= 4 || h <= 4) return src
    val step = ((w * h) / 40_000).coerceAtLeast(1)
    var minX = w
    var minY = h
    var maxX = -1
    var maxY = -1
    val rowPixels = IntArray(w)
    var y = 0
    while (y < h) {
      src.getPixels(rowPixels, 0, w, 0, y, w, 1)
      var x = 0
      while (x < w) {
        if (Color.alpha(rowPixels[x]) > minAlpha) {
          if (x < minX) minX = x
          if (x > maxX) maxX = x
          if (y < minY) minY = y
          if (y > maxY) maxY = y
        }
        x += if (step > 1) 2 else 1
      }
      y += if (step > 1) 2 else 1
    }
    if (maxX <= minX || maxY <= minY) return src
    val pad = 2
    val rect = Rect(
      (minX - pad).coerceAtLeast(0),
      (minY - pad).coerceAtLeast(0),
      (maxX + pad + 1).coerceAtMost(w),
      (maxY + pad + 1).coerceAtMost(h),
    )
    val cw = (rect.width()).coerceAtLeast(2)
    val ch = (rect.height()).coerceAtLeast(2)
    return if (cw == w && ch == h) src else Bitmap.createBitmap(src, rect.left, rect.top, cw, ch)
  }

  /**
   * Heuristic to detect if an imported PNG is likely a single standing character portrait/cutout
   * (rather than a 4x4 ChromaToons multi-part sprite grid).
   * Checks whether opaque pixels cross the exact grid centerlines continuously vertically/horizontally.
   */
  fun isLikelySingleFullBodyPng(path: String?): Boolean {
    val bmp = loadSourceBitmap(path) ?: return false
    if (bmp.width < 16 || bmp.height < 16) return true
    val midX = bmp.width / 2
    val midY = bmp.height / 2
    var centerColOpaque = 0
    val samples = 24
    for (i in 0 until samples) {
      val py = ((i + 0.5f) / samples * bmp.height).toInt().coerceIn(0, bmp.height - 1)
      if (Color.alpha(bmp.getPixel(midX, py)) > 20) centerColOpaque++
    }
    // In a single standing cutout, the center vertical axis passes through head + torso + waist (>45% opaque),
    // whereas in a 4x4 grid, grid gaps/gutters keep the exact center seams low or fragmented.
    // Also tall aspect ratio (h > w * 1.15) strongly indicates a standing full-body PNG!
    val aspectTall = bmp.height > bmp.width * 1.15f
    return aspectTall || centerColOpaque >= (samples * 0.52f)
  }

  fun getSingleBodyBitmap(path: String?): Bitmap? {
    if (path.isNullOrBlank()) return null
    trimmedSingleCache[path]?.let { return it }
    val raw = loadSourceBitmap(path) ?: return null
    val trimmed = trimTransparentBounds(raw)
    trimmedSingleCache[path] = trimmed
    return trimmed
  }

  fun getParts(
    path: String?,
    customCrops: List<SpritePartCrop> = emptyList(),
    asSingleBody: Boolean = false,
  ): SlicedSpriteRig? {
    if (path.isNullOrBlank()) return null
    if (asSingleBody) {
      val full = getSingleBodyBitmap(path) ?: return null
      return SlicedSpriteRig(emptyMap(), null, null, emptyMap(), fullBodyBitmap = full)
    }
    val effectiveCrops = if (customCrops.isNotEmpty()) customCrops else defaultGrid4x4Crops()
    val cacheKey = "$path#${effectiveCrops.hashCode()}"
    rigCache[cacheKey]?.let { return it }

    val full = loadSourceBitmap(path) ?: return null
    val boneMap = mutableMapOf<BoneId, Bitmap>()
    val cropMap = mutableMapOf<SpriteSlot, SpritePartCrop>()
    var eyesBmp: Bitmap? = null
    var mouthBmp: Bitmap? = null
    var hairBmp: Bitmap? = null

    effectiveCrops.forEach { crop ->
      cropMap[crop.slot] = crop
      val x = (crop.xNorm * full.width).toInt().coerceIn(0, (full.width - 2).coerceAtLeast(0))
      val y = (crop.yNorm * full.height).toInt().coerceIn(0, (full.height - 2).coerceAtLeast(0))
      val w = (crop.wNorm * full.width).toInt().coerceIn(2, (full.width - x).coerceAtLeast(2))
      val h = (crop.hNorm * full.height).toInt().coerceIn(2, (full.height - y).coerceAtLeast(2))
      val rawSlice = Bitmap.createBitmap(full, x, y, w, h)
      val slice = trimTransparentBounds(rawSlice)
      when (crop.slot) {
        SpriteSlot.EYES -> eyesBmp = slice
        SpriteSlot.MOUTH -> mouthBmp = slice
        SpriteSlot.HAIR -> hairBmp = slice
        else -> crop.slot.boneId?.let { boneMap[it] = slice }
      }
    }

    val rig = SlicedSpriteRig(boneMap, eyesBmp, mouthBmp, cropMap, hair = hairBmp)
    rigCache[cacheKey] = rig
    return rig
  }

  /**
   * Loads an independent custom PNG part for the Custom Character Creator without destroying
   * user-chosen framing, downscaling safely if oversized so memory stays low.
   */
  fun loadPartBitmap(path: String?, maxDimPx: Int = 768): Bitmap? {
    if (path.isNullOrBlank()) return null
    val cacheKey = "part::$path"
    sourceCache[cacheKey]?.let { cached ->
      if (!cached.isRecycled && cached.width > 0 && cached.height > 0) return cached
      sourceCache.remove(cacheKey)
    }
    val file = File(path)
    if (!file.exists()) return null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    val largest = maxOf(bounds.outWidth, bounds.outHeight)
    while (largest / sample > maxDimPx * 2 && sample < 16) sample *= 2
    val opts = BitmapFactory.Options().apply {
      inSampleSize = sample
      inPreferredConfig = Bitmap.Config.ARGB_8888
    }
    val bmp = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return null
    sourceCache[cacheKey] = bmp
    return bmp
  }

  fun invalidate(path: String) {
    sourceCache.remove(path)
    sourceCache.remove("part::$path")
    trimmedSingleCache.remove(path)
    rigCache.keys.filter { it.startsWith(path) }.forEach { rigCache.remove(it) }
  }
}
