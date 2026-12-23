package com.example.studio.rig

import com.example.studio.model.BodyBuild
import com.example.studio.model.CharacterCategory
import com.example.studio.model.CharacterOutfit
import com.example.studio.model.CharacterRigStyle
import com.example.studio.model.FootwearStyle
import com.example.studio.model.HairStyle

/**
 * +68 additional built-in human presets (doubling human cast from 68 -> 136):
 * - +10 Devi-Devta (total 20)
 * - +9 Leaders (total 18)
 * - +11 Village (total 22)
 * - +38 Roles (total 76), including screenshot-inspired couple & modern characters.
 */
object ExpandedCharacterPresets {
  val presets: List<BuiltInCharacterPreset> = listOf(
    // ===== +10 Devi-Devta & Sacred Figures (total 20) =====
    BuiltInCharacterPreset(
      id = "maa_lakshmi", name = "Maa Lakshmi", roleTag = "Devi-Devta", isProfessional = false, category = CharacterCategory.DEVI_DEVTA,
      style = CharacterRigStyle(
        presetId = "maa_lakshmi", skinColorHex = 0xFFFDE68A, shirtColorHex = 0xFFDC2626,
        pantsColorHex = 0xFFB91C1C, hairColorHex = 0xFFFACC15, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.CROWN_RAJA, outfit = CharacterOutfit.SAREE_TRADITIONAL,
        bodyBuild = BodyBuild.SLIM, hasBindi = true, hasHalo = true, hasNeckChain = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "maa_saraswati", name = "Maa Saraswati", roleTag = "Devi-Devta", isProfessional = false, category = CharacterCategory.DEVI_DEVTA,
      style = CharacterRigStyle(
        presetId = "maa_saraswati", skinColorHex = 0xFFFEF3C7, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFE2E8F0, hairColorHex = 0xFFFACC15, accentColorHex = 0xFF0EA5E9,
        hairStyle = HairStyle.CROWN_RAJA, outfit = CharacterOutfit.SAREE_TRADITIONAL,
        bodyBuild = BodyBuild.SLIM, hasBindi = true, hasHalo = true, hasNeckChain = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "maa_parvati", name = "Maa Parvati", roleTag = "Devi-Devta", isProfessional = false, category = CharacterCategory.DEVI_DEVTA,
      style = CharacterRigStyle(
        presetId = "maa_parvati", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFF059669,
        pantsColorHex = 0xFF047857, hairColorHex = 0xFFFACC15, accentColorHex = 0xFF059669,
        hairStyle = HairStyle.CROWN_RAJA, outfit = CharacterOutfit.SAREE_TRADITIONAL,
        bodyBuild = BodyBuild.SLIM, hasBindi = true, hasHalo = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "maa_kali", name = "Maa Kali", roleTag = "Devi-Devta", isProfessional = false, category = CharacterCategory.DEVI_DEVTA,
      style = CharacterRigStyle(
        presetId = "maa_kali", skinColorHex = 0xFF1E293B, shirtColorHex = 0xFFDC2626,
        pantsColorHex = 0xFF7F1D1D, hairColorHex = 0xFF09090B, accentColorHex = 0xFFEF4444,
        hairStyle = HairStyle.LONG_WAVY, outfit = CharacterOutfit.SAREE_TRADITIONAL,
        bodyBuild = BodyBuild.MUSCULAR, hasBindi = true, hasTilak = true, hasHalo = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "surya_dev", name = "Surya Dev", roleTag = "Devi-Devta", isProfessional = false, category = CharacterCategory.DEVI_DEVTA,
      style = CharacterRigStyle(
        presetId = "surya_dev", skinColorHex = 0xFFFDBA74, shirtColorHex = 0xFFF59E0B,
        pantsColorHex = 0xFFEA580C, hairColorHex = 0xFFFACC15, accentColorHex = 0xFFEA580C,
        hairStyle = HairStyle.CROWN_RAJA, outfit = CharacterOutfit.RAJA_ROYAL,
        bodyBuild = BodyBuild.MUSCULAR, hasTilak = true, hasHalo = true, hasNeckChain = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "kartikeya", name = "Kartikeya Ji", roleTag = "Devi-Devta", isProfessional = false, category = CharacterCategory.DEVI_DEVTA,
      style = CharacterRigStyle(
        presetId = "kartikeya", skinColorHex = 0xFFF2C29B, shirtColorHex = 0xFF0284C7,
        pantsColorHex = 0xFFFACC15, hairColorHex = 0xFFFACC15, accentColorHex = 0xFF10B981,
        hairStyle = HairStyle.CROWN_RAJA, outfit = CharacterOutfit.PUJARI_ANGAVASTRAM,
        bodyBuild = BodyBuild.MUSCULAR, hasTilak = true, hasHalo = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "narad_muni", name = "Narad Muni", roleTag = "Devi-Devta", isProfessional = false, category = CharacterCategory.DEVI_DEVTA,
      style = CharacterRigStyle(
        presetId = "narad_muni", skinColorHex = 0xFFE8B48E, shirtColorHex = 0xFFFEF3C7,
        pantsColorHex = 0xFFF59E0B, hairColorHex = 0xFF1C1917, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.BRAID_BUN, outfit = CharacterOutfit.PUJARI_ANGAVASTRAM,
        hasTilak = true, hasHalo = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "sai_baba", name = "Sai Baba", roleTag = "Devi-Devta", isProfessional = false, category = CharacterCategory.DEVI_DEVTA,
      style = CharacterRigStyle(
        presetId = "sai_baba", skinColorHex = 0xFFE0AC82, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFE2E8F0, hairColorHex = 0xFFF8FAFC, accentColorHex = 0xFFF59E0B,
        hairStyle = HairStyle.TURBAN_PAGRI, outfit = CharacterOutfit.SADHU_SAFFRON,
        hasBeard = true, hasMoustache = true, hasHalo = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "guru_nanak", name = "Guru Nanak Ji", roleTag = "Devi-Devta", isProfessional = false, category = CharacterCategory.DEVI_DEVTA,
      style = CharacterRigStyle(
        presetId = "guru_nanak", skinColorHex = 0xFFE6B28D, shirtColorHex = 0xFFFEF3C7,
        pantsColorHex = 0xFFF59E0B, hairColorHex = 0xFFF59E0B, accentColorHex = 0xFFEA580C,
        hairStyle = HairStyle.TURBAN_PAGRI, outfit = CharacterOutfit.KURTA_DHOTI,
        hasBeard = true, hasMoustache = true, hasHalo = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "sant_kabir", name = "Sant Kabir", roleTag = "Devi-Devta", isProfessional = false, category = CharacterCategory.DEVI_DEVTA,
      style = CharacterRigStyle(
        presetId = "sant_kabir", skinColorHex = 0xFFDBA47A, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFCBD5E1, hairColorHex = 0xFFF8FAFC, accentColorHex = 0xFF0EA5E9,
        hairStyle = HairStyle.GANDHI_CAP, outfit = CharacterOutfit.KURTA_DHOTI,
        hasBeard = true, hasMoustache = true, hasHalo = true,
      ),
    ),

    // ===== +9 Political Leaders (total 18) =====
    BuiltInCharacterPreset(
      id = "leader_amit_shah", name = "Amit Shah Ji", roleTag = "Leader", isProfessional = false, category = CharacterCategory.LEADERS,
      style = CharacterRigStyle(
        presetId = "leader_amit_shah", skinColorHex = 0xFFE8B48E, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFE2E8F0, hairColorHex = 0xFFCBD5E1, accentColorHex = 0xFFEA580C,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.NETAJI_JACKET,
        bodyBuild = BodyBuild.HEAVY, hasBeard = true, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "leader_nitish", name = "Nitish Kumar", roleTag = "Leader", isProfessional = false, category = CharacterCategory.LEADERS,
      style = CharacterRigStyle(
        presetId = "leader_nitish", skinColorHex = 0xFFDBA47A, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFE2E8F0, hairColorHex = 0xFF94A3B8, accentColorHex = 0xFF16A34A,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.NETAJI_JACKET,
        hasGlasses = true, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "leader_stalin", name = "M.K. Stalin", roleTag = "Leader", isProfessional = false, category = CharacterCategory.LEADERS,
      style = CharacterRigStyle(
        presetId = "leader_stalin", skinColorHex = 0xFFCE926B, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFF8FAFC, hairColorHex = 0xFF1C1917, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.KURTA_DHOTI,
        hasMoustache = true, hasGlasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "leader_chandrababu", name = "Naidu Ji", roleTag = "Leader", isProfessional = false, category = CharacterCategory.LEADERS,
      style = CharacterRigStyle(
        presetId = "leader_chandrababu", skinColorHex = 0xFFDBA47A, shirtColorHex = 0xFFFEF08A,
        pantsColorHex = 0xFF334155, hairColorHex = 0xFFCBD5E1, accentColorHex = 0xFFEAB308,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.NETAJI_JACKET,
        hasGlasses = true, hasBeard = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "leader_priyanka", name = "Priyanka Ji", roleTag = "Leader", isProfessional = false, category = CharacterCategory.LEADERS,
      style = CharacterRigStyle(
        presetId = "leader_priyanka", skinColorHex = 0xFFF0C09B, shirtColorHex = 0xFF0EA5E9,
        pantsColorHex = 0xFF0284C7, hairColorHex = 0xFF292524, accentColorHex = 0xFFF8FAFC,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.SAREE_TRADITIONAL,
        bodyBuild = BodyBuild.SLIM, hasBindi = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "leader_owaisi", name = "Owaisi Ji", roleTag = "Leader", isProfessional = false, category = CharacterCategory.LEADERS,
      style = CharacterRigStyle(
        presetId = "leader_owaisi", skinColorHex = 0xFFE2AB83, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFE2E8F0, hairColorHex = 0xFF047857, accentColorHex = 0xFFF8FAFC,
        hairStyle = HairStyle.GANDHI_CAP, outfit = CharacterOutfit.NETAJI_JACKET,
        hasBeard = true, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "leader_kangana", name = "Kangana MP", roleTag = "Leader", isProfessional = false, category = CharacterCategory.LEADERS,
      style = CharacterRigStyle(
        presetId = "leader_kangana", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFFFCE7F3,
        pantsColorHex = 0xFFBE185D, hairColorHex = 0xFF292524, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.LONG_WAVY, outfit = CharacterOutfit.SAREE_TRADITIONAL,
        bodyBuild = BodyBuild.SLIM, hasBindi = true, hasSunglasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "leader_putin", name = "Putin", roleTag = "World Leader", isProfessional = false, category = CharacterCategory.LEADERS,
      style = CharacterRigStyle(
        presetId = "leader_putin", skinColorHex = 0xFFF3C6A5, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFFCBD5E1, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.TEACHER_FORMAL,
        bodyBuild = BodyBuild.MUSCULAR,
      ),
    ),
    BuiltInCharacterPreset(
      id = "leader_biden", name = "Biden", roleTag = "World Leader", isProfessional = false, category = CharacterCategory.LEADERS,
      style = CharacterRigStyle(
        presetId = "leader_biden", skinColorHex = 0xFFF3C6A5, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF1E3A8A, hairColorHex = 0xFFF1F5F9, accentColorHex = 0xFF2563EB,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.TEACHER_FORMAL,
        hasSunglasses = true,
      ),
    ),

    // ===== +11 Village & Folk (total 22) =====
    BuiltInCharacterPreset(
      id = "gram_sarpanch", name = "Gram Sarpanch", roleTag = "Village Head", isProfessional = false, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "gram_sarpanch", skinColorHex = 0xFFE2AB83, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFE2E8F0, hairColorHex = 0xFFDC2626, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.TURBAN_PAGRI, outfit = CharacterOutfit.NETAJI_JACKET,
        bodyBuild = BodyBuild.HEAVY, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "chaiwala_bhaiya", name = "Chaiwala Bhaiya", roleTag = "Chai Stall", isProfessional = false, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "chaiwala_bhaiya", skinColorHex = 0xFFDBA47A, shirtColorHex = 0xFFFEF08A,
        pantsColorHex = 0xFF475569, hairColorHex = 0xFF1C1917, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.MOHAWK_HERO, outfit = CharacterOutfit.CHECK_SHIRT,
        hasCheckPattern = true, hasMoustache = true, hasGamcha = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "lohar_blacksmith", name = "Lohar Kaka", roleTag = "Blacksmith", isProfessional = false, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "lohar_blacksmith", skinColorHex = 0xFFCE926B, shirtColorHex = 0xFF334155,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFFEA580C, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.TURBAN_PAGRI, outfit = CharacterOutfit.WORKER_VEST,
        bodyBuild = BodyBuild.MUSCULAR, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "kumhar_potter", name = "Kumhar Chacha", roleTag = "Potter", isProfessional = false, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "kumhar_potter", skinColorHex = 0xFFD99E76, shirtColorHex = 0xFFFDE68A,
        pantsColorHex = 0xFF92400E, hairColorHex = 0xFFCBD5E1, accentColorHex = 0xFFB45309,
        hairStyle = HairStyle.BALD_SIDE_TUFTS, outfit = CharacterOutfit.VEST_LUNGI,
        hasMoustache = true, hasWrinkles = true, hasGamcha = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dhobi_washerman", name = "Dhobi Bhaiya", roleTag = "Washerman", isProfessional = false, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "dhobi_washerman", skinColorHex = 0xFFD59870, shirtColorHex = 0xFFBAE6FD,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFFF8FAFC, accentColorHex = 0xFF0284C7,
        hairStyle = HairStyle.GANDHI_CAP, outfit = CharacterOutfit.KURTA_DHOTI,
        hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "nai_barber", name = "Nai Master", roleTag = "Barber", isProfessional = false, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "nai_barber", skinColorHex = 0xFFE2AB83, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF334155, hairColorHex = 0xFF1C1917, accentColorHex = 0xFF0EA5E9,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.CASUAL,
        hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "darji_tailor", name = "Darji Master", roleTag = "Tailor", isProfessional = false, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "darji_tailor", skinColorHex = 0xFFE6B28D, shirtColorHex = 0xFFFEF3C7,
        pantsColorHex = 0xFF475569, hairColorHex = 0xFF94A3B8, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.CHECK_SHIRT,
        hasCheckPattern = true, hasGlasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "charwaha_shepherd", name = "Charwaha Boy", roleTag = "Shepherd", isProfessional = false, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "charwaha_shepherd", skinColorHex = 0xFFCE926B, shirtColorHex = 0xFFEF4444,
        pantsColorHex = 0xFFF8FAFC, hairColorHex = 0xFFEF4444, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.TURBAN_PAGRI, outfit = CharacterOutfit.KURTA_DHOTI,
        footwearStyle = FootwearStyle.CHAPPAL,
      ),
    ),
    BuiltInCharacterPreset(
      id = "gaushala_gopal", name = "Gopal Bhaiya", roleTag = "Dairy Farm", isProfessional = false, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "gaushala_gopal", skinColorHex = 0xFFE0AC82, shirtColorHex = 0xFFFDE047,
        pantsColorHex = 0xFF92400E, hairColorHex = 0xFF1C1917, accentColorHex = 0xFF16A34A,
        hairStyle = HairStyle.SWEPT_SIDE_HAIR, outfit = CharacterOutfit.KURTA_DHOTI,
      ),
    ),
    BuiltInCharacterPreset(
      id = "gaon_dulhan", name = "Gaon Dulhan", roleTag = "Village Bride", isProfessional = false, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "gaon_dulhan", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFFDC2626,
        pantsColorHex = 0xFF991B1B, hairColorHex = 0xFF18181B, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.BRAID_BUN, outfit = CharacterOutfit.SAREE_TRADITIONAL,
        bodyBuild = BodyBuild.SLIM, hasBindi = true, hasNeckChain = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "gaon_nani", name = "Nani Amma", roleTag = "Grandma", isProfessional = false, category = CharacterCategory.VILLAGE,
      style = CharacterRigStyle(
        presetId = "gaon_nani", skinColorHex = 0xFFE6B28D, shirtColorHex = 0xFFE0F2FE,
        pantsColorHex = 0xFF0284C7, hairColorHex = 0xFFF1F5F9, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.BRAID_BUN, outfit = CharacterOutfit.SAREE_TRADITIONAL,
        bodyBuild = BodyBuild.SLIM, hasGlasses = true, hasBindi = true, hasWrinkles = true, hasWalkingStick = true, heightFactor = 0.92f,
      ),
    ),

    // ===== +38 Roles & Modern Characters (total 76) =====
    // Screenshot-inspired hero pair first!
    BuiltInCharacterPreset(
      id = "cool_boy_arjun", name = "Cool Arjun", roleTag = "Hero Boy", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "cool_boy_arjun", skinColorHex = 0xFFF5C5A3, shirtColorHex = 0xFFF1F5F9,
        pantsColorHex = 0xFF18181B, hairColorHex = 0xFF14161F, accentColorHex = 0xFF06B6D4,
        shoeColorHex = 0xFF334155, hairStyle = HairStyle.SWEPT_SIDE_HAIR,
        outfit = CharacterOutfit.CHECK_SHIRT, footwearStyle = FootwearStyle.SHOES,
        hasSunglasses = true, hasNeckChain = true, hasCheckPattern = true, hasBeard = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_girl_ananya", name = "Cute Ananya", roleTag = "Heroine Girl", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "cute_girl_ananya", skinColorHex = 0xFFFAD3BA, shirtColorHex = 0xFFFBCFE8,
        pantsColorHex = 0xFFF9A8D4, hairColorHex = 0xFF3F2316, accentColorHex = 0xFFEC4899,
        shoeColorHex = 0xFF475569, hairStyle = HairStyle.LONG_STRAIGHT,
        outfit = CharacterOutfit.PARTY_DRESS, bodyBuild = BodyBuild.SLIM,
        footwearStyle = FootwearStyle.SHOES, hasDressRibbon = true, hasCheekBlush = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_pilot", name = "Captain Pilot", roleTag = "Aviation", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_pilot", skinColorHex = 0xFFE8B48E, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF0F172A, hairColorHex = 0xFF0F172A, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.POLICE_CAP, outfit = CharacterOutfit.TEACHER_FORMAL, hasSunglasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_air_hostess", name = "Air Hostess", roleTag = "Crew", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_air_hostess", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFFBE185D,
        pantsColorHex = 0xFF831843, hairColorHex = 0xFF18181B, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.BRAID_BUN, outfit = CharacterOutfit.PARTY_DRESS,
        bodyBuild = BodyBuild.SLIM, hasDressRibbon = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_scientist", name = "Dr. Scientist", roleTag = "Lab", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_scientist", skinColorHex = 0xFFE6B28D, shirtColorHex = 0xFFFFFFFF,
        pantsColorHex = 0xFF334155, hairColorHex = 0xFFE2E8F0, accentColorHex = 0xFF0EA5E9,
        hairStyle = HairStyle.MOHAWK_HERO, outfit = CharacterOutfit.DOCTOR_COAT, hasGlasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_astronaut", name = "Astronaut", roleTag = "Space", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_astronaut", skinColorHex = 0xFFF0C09B, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFE2E8F0, hairColorHex = 0xFF1C1917, accentColorHex = 0xFFEA580C,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.SPORTS_JERSEY,
        bodyBuild = BodyBuild.MUSCULAR, hasSunglasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_detective", name = "Detective", roleTag = "Mystery", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_detective", skinColorHex = 0xFFE2AB83, shirtColorHex = 0xFF78350F,
        pantsColorHex = 0xFF451A03, hairColorHex = 0xFF78350F, accentColorHex = 0xFFF59E0B,
        hairStyle = HairStyle.GANDHI_CAP, outfit = CharacterOutfit.TEACHER_FORMAL,
        hasMoustache = true, hasGlasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_photographer", name = "Photographer", roleTag = "Media", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_photographer", skinColorHex = 0xFFE8B48E, shirtColorHex = 0xFF0EA5E9,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFF1C1917, accentColorHex = 0xFFF97316,
        hairStyle = HairStyle.SWEPT_SIDE_HAIR, outfit = CharacterOutfit.WORKER_VEST, hasSunglasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_youtuber", name = "YouTuber Vlogger", roleTag = "Creator", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_youtuber", skinColorHex = 0xFFF2C29B, shirtColorHex = 0xFFEF4444,
        pantsColorHex = 0xFF18181B, hairColorHex = 0xFF14161F, accentColorHex = 0xFF38BDF8,
        hairStyle = HairStyle.SWEPT_SIDE_HAIR, outfit = CharacterOutfit.CASUAL,
        hasNeckChain = true, hasSunglasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_gamer_boy", name = "Pro Gamer", roleTag = "Esports", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_gamer_boy", skinColorHex = 0xFFF0C09B, shirtColorHex = 0xFF6366F1,
        pantsColorHex = 0xFF0F172A, hairColorHex = 0xFF18181B, accentColorHex = 0xFF22D3EE,
        hairStyle = HairStyle.MOHAWK_HERO, outfit = CharacterOutfit.CASUAL, hasGlasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_singer_pop", name = "Pop Singer", roleTag = "Music", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_singer_pop", skinColorHex = 0xFFE8B48E, shirtColorHex = 0xFF9333EA,
        pantsColorHex = 0xFF18181B, hairColorHex = 0xFF14161F, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.SWEPT_SIDE_HAIR, outfit = CharacterOutfit.CHECK_SHIRT,
        hasCheckPattern = true, hasNeckChain = true, hasSunglasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_dancer_girl", name = "Classical Dancer", roleTag = "Dance", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_dancer_girl", skinColorHex = 0xFFF2C29B, shirtColorHex = 0xFFEC4899,
        pantsColorHex = 0xFFFACC15, hairColorHex = 0xFF18181B, accentColorHex = 0xFFFDE047,
        hairStyle = HairStyle.BRAID_BUN, outfit = CharacterOutfit.SAREE_TRADITIONAL,
        bodyBuild = BodyBuild.SLIM, hasBindi = true, hasNeckChain = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_footballer", name = "Footballer", roleTag = "Sports", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_footballer", skinColorHex = 0xFFE0AC82, shirtColorHex = 0xFF2563EB,
        pantsColorHex = 0xFFFFFFFF, hairColorHex = 0xFF18181B, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.MOHAWK_HERO, outfit = CharacterOutfit.SPORTS_JERSEY,
        bodyBuild = BodyBuild.MUSCULAR,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_boxer", name = "Boxer Champ", roleTag = "Sports", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_boxer", skinColorHex = 0xFFCE926B, shirtColorHex = 0xFFDC2626,
        pantsColorHex = 0xFF991B1B, hairColorHex = 0xFF18181B, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.SHORT_CROP, outfit = CharacterOutfit.SPORTS_JERSEY,
        bodyBuild = BodyBuild.MUSCULAR,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_commando", name = "Army Commando", roleTag = "Defence", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_commando", skinColorHex = 0xFFDBA47A, shirtColorHex = 0xFF14532D,
        pantsColorHex = 0xFF166534, hairColorHex = 0xFF18181B, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.SHORT_CROP, outfit = CharacterOutfit.FAUJI_CAMO,
        bodyBuild = BodyBuild.MUSCULAR, hasSunglasses = true, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_navy_officer", name = "Navy Officer", roleTag = "Defence", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_navy_officer", skinColorHex = 0xFFE8B48E, shirtColorHex = 0xFFFFFFFF,
        pantsColorHex = 0xFFF8FAFC, hairColorHex = 0xFFF8FAFC, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.POLICE_CAP, outfit = CharacterOutfit.TEACHER_FORMAL,
        bodyBuild = BodyBuild.MUSCULAR,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_banker", name = "Bank Manager", roleTag = "Finance", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_banker", skinColorHex = 0xFFE6B28D, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFF334155, accentColorHex = 0xFF0EA5E9,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.TEACHER_FORMAL, hasGlasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_delivery_rider", name = "Delivery Rider", roleTag = "Service", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_delivery_rider", skinColorHex = 0xFFE0AC82, shirtColorHex = 0xFFEA580C,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFFEA580C, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.GANDHI_CAP, outfit = CharacterOutfit.CASUAL,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_auto_driver", name = "Auto Driver", roleTag = "Transport", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_auto_driver", skinColorHex = 0xFFDBA47A, shirtColorHex = 0xFF94A3B8,
        pantsColorHex = 0xFF475569, hairColorHex = 0xFF1C1917, accentColorHex = 0xFF16A34A,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.CASUAL, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_collector_ias", name = "IAS Collector", roleTag = "Admin", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_collector_ias", skinColorHex = 0xFFE8B48E, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF0F172A, hairColorHex = 0xFF18181B, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.TEACHER_FORMAL, hasGlasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_judge_lady", name = "Lady Judge", roleTag = "Court", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_judge_lady", skinColorHex = 0xFFF0C09B, shirtColorHex = 0xFF0F172A,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFF292524, accentColorHex = 0xFFF8FAFC,
        hairStyle = HairStyle.BRAID_BUN, outfit = CharacterOutfit.VAKIL_COAT,
        bodyBuild = BodyBuild.SLIM, hasGlasses = true, hasBindi = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_lawyer_lady", name = "Lady Advocate", roleTag = "Court", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_lawyer_lady", skinColorHex = 0xFFE8B48E, shirtColorHex = 0xFF0F172A,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFF1C1917, accentColorHex = 0xFFFFFFFF,
        hairStyle = HairStyle.LONG_STRAIGHT, outfit = CharacterOutfit.VAKIL_COAT,
        bodyBuild = BodyBuild.SLIM, hasBindi = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_college_girl", name = "College Girl", roleTag = "Student", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_college_girl", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFF38BDF8,
        pantsColorHex = 0xFFF8FAFC, hairColorHex = 0xFF292524, accentColorHex = 0xFFF472B6,
        hairStyle = HairStyle.PONYTAIL, outfit = CharacterOutfit.SALWAR_KAMEEZ,
        bodyBuild = BodyBuild.SLIM, hasDressRibbon = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_hostel_boy", name = "Hostel Boy", roleTag = "Student", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_hostel_boy", skinColorHex = 0xFFE6B28D, shirtColorHex = 0xFF22C55E,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFF14161F, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.SWEPT_SIDE_HAIR, outfit = CharacterOutfit.CHECK_SHIRT,
        hasCheckPattern = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_bride_sister", name = "Stylish Didi", roleTag = "Family", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_bride_sister", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFFA855F7,
        pantsColorHex = 0xFF7E22CE, hairColorHex = 0xFF292524, accentColorHex = 0xFFFDE047,
        hairStyle = HairStyle.LONG_STRAIGHT, outfit = CharacterOutfit.FROCK_DRESS,
        bodyBuild = BodyBuild.SLIM, hasDressRibbon = true, hasBindi = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_groom_brother", name = "Dulha Raja", roleTag = "Family", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_groom_brother", skinColorHex = 0xFFF0C09B, shirtColorHex = 0xFFFEF3C7,
        pantsColorHex = 0xFF991B1B, hairColorHex = 0xFFDC2626, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.TURBAN_PAGRI, outfit = CharacterOutfit.RAJA_ROYAL,
        hasNeckChain = true, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_magic_genie", name = "Jinn / Genie", roleTag = "Fantasy", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_magic_genie", skinColorHex = 0xFF38BDF8, shirtColorHex = 0xFF7C3AED,
        pantsColorHex = 0xFFFACC15, hairColorHex = 0xFF0F172A, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.BRAID_BUN, outfit = CharacterOutfit.RAJA_ROYAL,
        bodyBuild = BodyBuild.MUSCULAR, hasBeard = true, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_pirate_captain", name = "Pirate Captain", roleTag = "Adventure", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_pirate_captain", skinColorHex = 0xFFE2AB83, shirtColorHex = 0xFF991B1B,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFF991B1B, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.TURBAN_PAGRI, outfit = CharacterOutfit.TEACHER_FORMAL,
        hasBeard = true, hasMoustache = true, hasSunglasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_cowboy", name = "Cowboy Hero", roleTag = "Western", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_cowboy", skinColorHex = 0xFFE8B48E, shirtColorHex = 0xFFDC2626,
        pantsColorHex = 0xFF1D4ED8, hairColorHex = 0xFF78350F, accentColorHex = 0xFFF59E0B,
        hairStyle = HairStyle.GANDHI_CAP, outfit = CharacterOutfit.CHECK_SHIRT,
        hasCheckPattern = true, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_ninja_hero", name = "Ninja Fighter", roleTag = "Action", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_ninja_hero", skinColorHex = 0xFFF0C09B, shirtColorHex = 0xFF0F172A,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFF09090B, accentColorHex = 0xFFEF4444,
        hairStyle = HairStyle.MOHAWK_HERO, outfit = CharacterOutfit.CASUAL,
        bodyBuild = BodyBuild.MUSCULAR,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_robot_robo", name = "Robo Chitti", roleTag = "Sci-Fi", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_robot_robo", skinColorHex = 0xFFCBD5E1, shirtColorHex = 0xFF64748B,
        pantsColorHex = 0xFF475569, hairColorHex = 0xFF0EA5E9, accentColorHex = 0xFF22D3EE,
        hairStyle = HairStyle.SHORT_CROP, outfit = CharacterOutfit.SPORTS_JERSEY,
        hasSunglasses = true, hasCheekBlush = false,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_alien_zuzu", name = "Alien Zuzu", roleTag = "Sci-Fi", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_alien_zuzu", skinColorHex = 0xFF86EFAC, shirtColorHex = 0xFF7C3AED,
        pantsColorHex = 0xFF4C1D95, hairColorHex = 0xFF16A34A, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.BALD, outfit = CharacterOutfit.SPORTS_JERSEY,
        bodyBuild = BodyBuild.KID, hasGlasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_ghost_bhoot", name = "Cute Bhoot", roleTag = "Spooky", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_ghost_bhoot", skinColorHex = 0xFFE2E8F0, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFCBD5E1, hairColorHex = 0xFF1E293B, accentColorHex = 0xFF38BDF8,
        hairStyle = HairStyle.LONG_WAVY, outfit = CharacterOutfit.SADHU_SAFFRON,
        hasCheekBlush = false,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_chef_lady", name = "Master Chef", roleTag = "Kitchen", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_chef_lady", skinColorHex = 0xFFF2C29B, shirtColorHex = 0xFFFFFFFF,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFF292524, accentColorHex = 0xFFEF4444,
        hairStyle = HairStyle.BRAID_BUN, outfit = CharacterOutfit.CHEF_APRON,
        bodyBuild = BodyBuild.SLIM, hasBindi = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_yoga_guru", name = "Yoga Teacher", roleTag = "Wellness", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_yoga_guru", skinColorHex = 0xFFE6B28D, shirtColorHex = 0xFF10B981,
        pantsColorHex = 0xFF065F46, hairColorHex = 0xFF18181B, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.BRAID_BUN, outfit = CharacterOutfit.SPORTS_JERSEY,
        bodyBuild = BodyBuild.SLIM, hasTilak = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_waiter_boy", name = "Hotel Waiter", roleTag = "Hospitality", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_waiter_boy", skinColorHex = 0xFFE2AB83, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF0F172A, hairColorHex = 0xFF1C1917, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.CHEF_APRON, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_gardener_mali", name = "Baghban Mali", roleTag = "Park", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_gardener_mali", skinColorHex = 0xFFDBA47A, shirtColorHex = 0xFF16A34A,
        pantsColorHex = 0xFF78350F, hairColorHex = 0xFF16A34A, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.GANDHI_CAP, outfit = CharacterOutfit.WORKER_VEST, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "role_principal", name = "School Principal", roleTag = "School", isProfessional = true, category = CharacterCategory.ROLES,
      style = CharacterRigStyle(
        presetId = "role_principal", skinColorHex = 0xFFE6B28D, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF334155, hairColorHex = 0xFFCBD5E1, accentColorHex = 0xFF7C3AED,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.TEACHER_FORMAL,
        hasGlasses = true, hasMoustache = true,
      ),
    ),
  )
}
