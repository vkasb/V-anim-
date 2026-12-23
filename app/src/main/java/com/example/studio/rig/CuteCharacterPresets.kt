package com.example.studio.rig

import com.example.studio.model.BodyBuild
import com.example.studio.model.CharacterCategory
import com.example.studio.model.CharacterOutfit
import com.example.studio.model.CharacterRigStyle
import com.example.studio.model.FootwearStyle
import com.example.studio.model.HairStyle
import com.example.studio.model.HandHeldProp

/**
 * Full 5-row "Cute" cartoon cast (75 rigged presets) inspired by the uploaded character sheet.
 * Every character supports all 15 bones, 3/4 & Front views, IK dragging, 20+26+17 animations,
 * lip-sync, eye blink, and live color editing.
 */
object CuteCharacterPresets {
  val presets: List<BuiltInCharacterPreset> = listOf(
    // ===== Row 1 (15) =====
    BuiltInCharacterPreset(
      id = "cute_specs_green_boy", name = "Specs Green Boy", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_specs_green_boy", skinColorHex = 0xFFF3C6A5, shirtColorHex = 0xFF7CB342,
        pantsColorHex = 0xFF4E342E, hairColorHex = 0xFF4A3122, accentColorHex = 0xFFF8FAFC,
        shoeColorHex = 0xFF5D4037, hairStyle = HairStyle.MESSY_TOUSLED, outfit = CharacterOutfit.CASUAL,
        hasGlasses = true, hasCheekBlush = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_chef_blonde_girl", name = "Blonde Chef Girl", roleTag = "Chef", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_chef_blonde_girl", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFE2E8F0, hairColorHex = 0xFFFBC02D, accentColorHex = 0xFFD32F2F,
        shoeColorHex = 0xFFC62828, hairStyle = HairStyle.PONYTAIL, outfit = CharacterOutfit.CHEF_APRON,
        hasGlasses = true, hasCheekBlush = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_olive_vest_boy", name = "Olive Vest Boy", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_olive_vest_boy", skinColorHex = 0xFFF3C6A5, shirtColorHex = 0xFF9E9D24,
        pantsColorHex = 0xFF3E2723, hairColorHex = 0xFF8D6E63, accentColorHex = 0xFFFFF8E1,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.TEACHER_FORMAL, hasCheekBlush = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_mustard_uncle", name = "Mustard Papa", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_mustard_uncle", skinColorHex = 0xFFEEC09B, shirtColorHex = 0xFFEF9A27,
        pantsColorHex = 0xFF5D4037, hairColorHex = 0xFF3E2723, accentColorHex = 0xFF6D4C41,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.CASUAL,
        hasMoustache = true, handProp = HandHeldProp.THAILA_BAG,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_reporter_red_girl", name = "Red Blazer Girl", roleTag = "Reporter", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_reporter_red_girl", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFFC62828,
        pantsColorHex = 0xFF37474F, hairColorHex = 0xFFD97724, accentColorHex = 0xFFF8FAFC,
        shoeColorHex = 0xFFC62828, hairStyle = HairStyle.LONG_WAVY, outfit = CharacterOutfit.BLAZER_SKIRT,
        bodyBuild = BodyBuild.SLIM, hasCheekBlush = true, handProp = HandHeldProp.MICROPHONE,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_caveman_spear", name = "Cave Hunter", roleTag = "Caveman", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_caveman_spear", skinColorHex = 0xFFE0AC84, shirtColorHex = 0xFFF59E0B,
        pantsColorHex = 0xFFF59E0B, hairColorHex = 0xFF6D4C41, accentColorHex = 0xFF78350F,
        hairStyle = HairStyle.CAVEMAN_SHAG, outfit = CharacterOutfit.CAVEMAN_PELT,
        footwearStyle = FootwearStyle.BAREFOOT, bodyBuild = BodyBuild.MUSCULAR,
        hasBeard = true, handProp = HandHeldProp.SPEAR_BHALA,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_striped_bag_girl", name = "Striped Skirt Girl", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_striped_bag_girl", skinColorHex = 0xFFF6D0B4, shirtColorHex = 0xFFFFF8E1,
        pantsColorHex = 0xFF1F2937, hairColorHex = 0xFF795548, accentColorHex = 0xFFB91C1C,
        hairStyle = HairStyle.PONYTAIL, outfit = CharacterOutfit.PARTY_DRESS,
        bodyBuild = BodyBuild.SLIM, hasCheekBlush = true, handProp = HandHeldProp.THAILA_BAG,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_ginger_cyan_boy", name = "Ginger Cyan Kid", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_ginger_cyan_boy", skinColorHex = 0xFFF5C9A8, shirtColorHex = 0xFF4DD0E1,
        pantsColorHex = 0xFF3B5998, hairColorHex = 0xFFD84315, accentColorHex = 0xFF0097A7,
        hairStyle = HairStyle.MESSY_KID, outfit = CharacterOutfit.STRIPED_TEE, bodyBuild = BodyBuild.KID,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_lime_boy", name = "Lime Sweater Boy", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_lime_boy", skinColorHex = 0xFFF3C6A5, shirtColorHex = 0xFF9CCC65,
        pantsColorHex = 0xFF37474F, hairColorHex = 0xFF8D6E63, accentColorHex = 0xFFF8FAFC,
        hairStyle = HairStyle.SHORT_CROP, outfit = CharacterOutfit.CASUAL, hasCheekBlush = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_shades_kid", name = "Shades White Kid", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_shades_kid", skinColorHex = 0xFFF3C6A5, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF1E3A8A, hairColorHex = 0xFF8D6E63, accentColorHex = 0xFF0F172A,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.TSHIRT_SHORTS,
        bodyBuild = BodyBuild.KID, hasSunglasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_cap_blazer_boy", name = "Cap Blazer Boy", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_cap_blazer_boy", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFF263238,
        pantsColorHex = 0xFF64748B, hairColorHex = 0xFF1D4ED8, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.REAL_BASEBALL_CAP, outfit = CharacterOutfit.DENIM_JACKET,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_mechanic_girl", name = "Mechanic Girl", roleTag = "Mechanic", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_mechanic_girl", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFF1D4ED8,
        pantsColorHex = 0xFF1E40AF, hairColorHex = 0xFF0284C7, accentColorHex = 0xFFF8FAFC,
        hairStyle = HairStyle.REAL_BASEBALL_CAP, outfit = CharacterOutfit.MECHANIC_DUNGAREE,
        hasCheekBlush = true, handProp = HandHeldProp.WRENCH_PANA,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_heroine_gold_mask", name = "Gold-Red Heroine", roleTag = "Hero", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_heroine_gold_mask", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFFDC2626,
        pantsColorHex = 0xFFFACC15, hairColorHex = 0xFF6D4C41, accentColorHex = 0xFFB91C1C,
        shoeColorHex = 0xFFDC2626, hairStyle = HairStyle.SUPERHERO_MASK, outfit = CharacterOutfit.HERO_CAPE_SUIT,
        footwearStyle = FootwearStyle.BOOTS, bodyBuild = BodyBuild.SLIM,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_heroine_blue_cape", name = "Blue-Cape Heroine", roleTag = "Hero", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_heroine_blue_cape", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFFDC2626,
        pantsColorHex = 0xFF1D4ED8, hairColorHex = 0xFF4E342E, accentColorHex = 0xFF1D4ED8,
        shoeColorHex = 0xFF1D4ED8, hairStyle = HairStyle.LONG_WAVY, outfit = CharacterOutfit.HERO_CAPE_SUIT,
        footwearStyle = FootwearStyle.BOOTS, bodyBuild = BodyBuild.SLIM,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_blonde_dentist", name = "Blonde Dentist", roleTag = "Doctor", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_blonde_dentist", skinColorHex = 0xFFF6D0B4, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF60A5FA, hairColorHex = 0xFFFDE047, accentColorHex = 0xFF38BDF8,
        hairStyle = HairStyle.FLUFFY_BOB, outfit = CharacterOutfit.DOCTOR_COAT,
        bodyBuild = BodyBuild.SLIM, hasCheekBlush = true,
      ),
    ),

    // ===== Row 2 (15) =====
    BuiltInCharacterPreset(
      id = "cute_olive_vest_papa", name = "Olive Sweater Papa", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_olive_vest_papa", skinColorHex = 0xFFEEC09B, shirtColorHex = 0xFF9E9D24,
        pantsColorHex = 0xFF263238, hairColorHex = 0xFF4E342E, accentColorHex = 0xFFF8FAFC,
        hairStyle = HairStyle.MESSY_TOUSLED, outfit = CharacterOutfit.TEACHER_FORMAL, hasMoustache = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_pony_capri_girl", name = "Pony Striped Girl", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_pony_capri_girl", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFFF1F5F9,
        pantsColorHex = 0xFF3B5998, hairColorHex = 0xFF795548, accentColorHex = 0xFFBE123C,
        hairStyle = HairStyle.PONYTAIL, outfit = CharacterOutfit.STRIPED_TEE,
        bodyBuild = BodyBuild.SLIM, hasCheekBlush = true, handProp = HandHeldProp.THAILA_BAG,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_straw_farmer", name = "Straw-Hat Farmer", roleTag = "Farmer", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_straw_farmer", skinColorHex = 0xFFE6B28D, shirtColorHex = 0xFF1D4ED8,
        pantsColorHex = 0xFF1E3A8A, hairColorHex = 0xFFD97706, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.COWBOY_HAT, outfit = CharacterOutfit.MECHANIC_DUNGAREE,
        hasMoustache = true, handProp = HandHeldProp.SPEAR_BHALA,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_yellow_cardigan_girl", name = "Yellow Cardigan Girl", roleTag = "Student", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_yellow_cardigan_girl", skinColorHex = 0xFFF6D0B4, shirtColorHex = 0xFFFACC15,
        pantsColorHex = 0xFF312E81, hairColorHex = 0xFF1C1917, accentColorHex = 0xFFF8FAFC,
        hairStyle = HairStyle.LONG_STRAIGHT, outfit = CharacterOutfit.BLAZER_SKIRT,
        bodyBuild = BodyBuild.SLIM, hasCheekBlush = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_scientist_lady", name = "Lab Scientist Lady", roleTag = "Doctor", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_scientist_lady", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFDC2626, hairColorHex = 0xFF6D4C41, accentColorHex = 0xFF0284C7,
        hairStyle = HairStyle.LONG_WAVY, outfit = CharacterOutfit.DOCTOR_COAT,
        bodyBuild = BodyBuild.SLIM, hasCheekBlush = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_woodman_beard", name = "Beard Woodsman", roleTag = "Worker", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_woodman_beard", skinColorHex = 0xFFE6B28D, shirtColorHex = 0xFF2563EB,
        pantsColorHex = 0xFFEA580C, hairColorHex = 0xFF1E40AF, accentColorHex = 0xFFFACC15,
        shoeColorHex = 0xFF78350F, hairStyle = HairStyle.REAL_BASEBALL_CAP, outfit = CharacterOutfit.CHECK_SHIRT,
        footwearStyle = FootwearStyle.BOOTS, hasBeard = true, handProp = HandHeldProp.AXE_KULHADI,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_blonde_jacket_girl", name = "Blonde Jacket Girl", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_blonde_jacket_girl", skinColorHex = 0xFFF6D0B4, shirtColorHex = 0xFF6D4C41,
        pantsColorHex = 0xFF263238, hairColorHex = 0xFFFACC15, accentColorHex = 0xFFF8FAFC,
        hairStyle = HairStyle.FLUFFY_BOB, outfit = CharacterOutfit.BLAZER_SKIRT,
        bodyBuild = BodyBuild.SLIM, hasCheekBlush = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_blonde_stripe_girl", name = "Blonde Bag Girl", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_blonde_stripe_girl", skinColorHex = 0xFFF6D0B4, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFFFDE047, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.FLUFFY_BOB, outfit = CharacterOutfit.STRIPED_TEE,
        bodyBuild = BodyBuild.SLIM, hasCheekBlush = true, handProp = HandHeldProp.THAILA_BAG,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_ginger_mic_boy", name = "Ginger Reporter", roleTag = "Reporter", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_ginger_mic_boy", skinColorHex = 0xFFF5C9A8, shirtColorHex = 0xFF1E3A8A,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFFEA580C, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.SPIKY_STANDING, outfit = CharacterOutfit.TEACHER_FORMAL,
        bodyBuild = BodyBuild.KID, handProp = HandHeldProp.MICROPHONE,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_red_glasses_lab", name = "Red Glasses Lab Girl", roleTag = "Doctor", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_red_glasses_lab", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFDC2626, hairColorHex = 0xFFB91C1C, accentColorHex = 0xFF0284C7,
        hairStyle = HairStyle.PONYTAIL, outfit = CharacterOutfit.DOCTOR_COAT,
        hasGlasses = true, bodyBuild = BodyBuild.SLIM, handProp = HandHeldProp.KITAB_BOOK,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_olive_grandpa", name = "Olive Grandpa", roleTag = "Elder", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_olive_grandpa", skinColorHex = 0xFFEEC09B, shirtColorHex = 0xFF65A30D,
        pantsColorHex = 0xFF713F12, hairColorHex = 0xFFE2E8F0, accentColorHex = 0xFFF8FAFC,
        hairStyle = HairStyle.BALD_SIDE_TUFTS, outfit = CharacterOutfit.CASUAL,
        hasWrinkles = true, handProp = HandHeldProp.WALKING_STICK,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_police_notes", name = "Police Officer", roleTag = "Police", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_police_notes", skinColorHex = 0xFFF3C6A5, shirtColorHex = 0xFF3B82F6,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFF1E3A8A, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.POLICE_CAP, outfit = CharacterOutfit.POLICE_SIPAHI,
        handProp = HandHeldProp.KITAB_BOOK,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_rainbow_lumberjack", name = "Rainbow Cap Beard", roleTag = "Worker", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_rainbow_lumberjack", skinColorHex = 0xFFE6B28D, shirtColorHex = 0xFFDC2626,
        pantsColorHex = 0xFF1E40AF, hairColorHex = 0xFFF97316, accentColorHex = 0xFF0284C7,
        shoeColorHex = 0xFF991B1B, hairStyle = HairStyle.REAL_BASEBALL_CAP, outfit = CharacterOutfit.CHECK_SHIRT,
        footwearStyle = FootwearStyle.BOOTS, hasBeard = true, handProp = HandHeldProp.AXE_KULHADI,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_white_blazer_girl", name = "White Blazer Girl", roleTag = "Student", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_white_blazer_girl", skinColorHex = 0xFFF6D0B4, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFFACC15, hairColorHex = 0xFF78350F, accentColorHex = 0xFF334155,
        hairStyle = HairStyle.FLUFFY_BOB, outfit = CharacterOutfit.BLAZER_SKIRT,
        bodyBuild = BodyBuild.SLIM, hasCheekBlush = true, handProp = HandHeldProp.KITAB_BOOK,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_red_nurse_doctor", name = "Curly Red Nurse", roleTag = "Nurse", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_red_nurse_doctor", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFFDC2626, hairColorHex = 0xFFB91C1C, accentColorHex = 0xFF0284C7,
        hairStyle = HairStyle.WOMAN_LONG_CURLY, outfit = CharacterOutfit.DOCTOR_COAT,
        bodyBuild = BodyBuild.SLIM, hasCheekBlush = true,
      ),
    ),

    // ===== Row 3 (15) =====
    BuiltInCharacterPreset(
      id = "cute_spiky_hero_kid", name = "Spiky Red Hero", roleTag = "Hero", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_spiky_hero_kid", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFFFACC15,
        pantsColorHex = 0xFFDC2626, hairColorHex = 0xFFDC2626, accentColorHex = 0xFFDC2626,
        shoeColorHex = 0xFFDC2626, hairStyle = HairStyle.SUPERHERO_MASK, outfit = CharacterOutfit.HERO_CAPE_SUIT,
        footwearStyle = FootwearStyle.BOOTS, bodyBuild = BodyBuild.KID,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_lavender_grandma", name = "Lavender Grandma", roleTag = "Elder", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_lavender_grandma", skinColorHex = 0xFFF0C6A8, shirtColorHex = 0xFFA855F7,
        pantsColorHex = 0xFF7E22CE, hairColorHex = 0xFFCBD5E1, accentColorHex = 0xFFE9D5FF,
        hairStyle = HairStyle.WOMAN_HIGH_BUN, outfit = CharacterOutfit.ANKLE_MAXI,
        hasGlasses = true, hasWrinkles = true, handProp = HandHeldProp.WALKING_STICK,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_smiling_doctor", name = "Smiling Male Doctor", roleTag = "Doctor", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_smiling_doctor", skinColorHex = 0xFFF3C6A5, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFF8D6E63, accentColorHex = 0xFF0EA5E9,
        hairStyle = HairStyle.SHORT_CROP, outfit = CharacterOutfit.DOCTOR_COAT,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_carnival_jester", name = "Carnival Jester", roleTag = "Jester", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_carnival_jester", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFF15803D,
        pantsColorHex = 0xFF15803D, hairColorHex = 0xFFDC2626, accentColorHex = 0xFF2563EB,
        shoeColorHex = 0xFFB91C1C, hairStyle = HairStyle.JESTER_HAT, outfit = CharacterOutfit.JESTER_MOTLEY,
        footwearStyle = FootwearStyle.BOOTS,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_black_heroine", name = "Charcoal Heroine", roleTag = "Hero", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_black_heroine", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFF334155,
        pantsColorHex = 0xFFB91C1C, hairColorHex = 0xFF1C1917, accentColorHex = 0xFFB91C1C,
        shoeColorHex = 0xFF1E293B, hairStyle = HairStyle.SUPERHERO_MASK, outfit = CharacterOutfit.HERO_CAPE_SUIT,
        footwearStyle = FootwearStyle.BOOTS, bodyBuild = BodyBuild.SLIM,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_afro_jacket_girl", name = "Afro Jacket Girl", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_afro_jacket_girl", skinColorHex = 0xFFF3C6A5, shirtColorHex = 0xFF5D4037,
        pantsColorHex = 0xFF475569, hairColorHex = 0xFF1C1917, accentColorHex = 0xFFF8FAFC,
        hairStyle = HairStyle.AFRO_CURLS, outfit = CharacterOutfit.DENIM_JACKET,
        bodyBuild = BodyBuild.SLIM, hasCheekBlush = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_ginger_green_kid", name = "Ginger Green Boy", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_ginger_green_kid", skinColorHex = 0xFFF5C9A8, shirtColorHex = 0xFF84CC16,
        pantsColorHex = 0xFF334155, hairColorHex = 0xFFEA580C, accentColorHex = 0xFFF8FAFC,
        hairStyle = HairStyle.AFRO_CURLS, outfit = CharacterOutfit.CASUAL, bodyBuild = BodyBuild.KID,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_blue_shirt_boy", name = "Sky Shirt Boy", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_blue_shirt_boy", skinColorHex = 0xFFF3C6A5, shirtColorHex = 0xFFBAE6FD,
        pantsColorHex = 0xFF1D4ED8, hairColorHex = 0xFF8D6E63, accentColorHex = 0xFFF8FAFC,
        hairStyle = HairStyle.SHORT_CROP, outfit = CharacterOutfit.TEACHER_FORMAL,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_pink_winter_girl", name = "Pink Scarf Girl", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_pink_winter_girl", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFF9333EA,
        pantsColorHex = 0xFF6B21A8, hairColorHex = 0xFFEC4899, accentColorHex = 0xFFF472B6,
        shoeColorHex = 0xFFEC4899, hairStyle = HairStyle.WINTER_BEANIE, outfit = CharacterOutfit.MODERN_HOODIE,
        bodyBuild = BodyBuild.KID, hasCheekBlush = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_pizza_chef", name = "Pizza Red Chef", roleTag = "Chef", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_pizza_chef", skinColorHex = 0xFFEEC09B, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF1C1917, hairColorHex = 0xFFF8FAFC, accentColorHex = 0xFFB91C1C,
        hairStyle = HairStyle.CHEF_TOQUE, outfit = CharacterOutfit.CAFE_APRON, hasCheekBlush = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_green_surgeon", name = "Green Scrubs Doctor", roleTag = "Doctor", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_green_surgeon", skinColorHex = 0xFFF3C6A5, shirtColorHex = 0xFF10B981,
        pantsColorHex = 0xFF059669, hairColorHex = 0xFF92400E, accentColorHex = 0xFFECFDF5,
        hairStyle = HairStyle.SWEPT_SIDE_HAIR, outfit = CharacterOutfit.NURSE_SCRUBS,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_cave_beard_axe", name = "Happy Cave Axe", roleTag = "Caveman", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_cave_beard_axe", skinColorHex = 0xFFE0AC84, shirtColorHex = 0xFFF59E0B,
        pantsColorHex = 0xFFF59E0B, hairColorHex = 0xFF5D4037, accentColorHex = 0xFF78350F,
        hairStyle = HairStyle.CAVEMAN_SHAG, outfit = CharacterOutfit.CAVEMAN_PELT,
        footwearStyle = FootwearStyle.BAREFOOT, bodyBuild = BodyBuild.HEAVY,
        hasBeard = true, handProp = HandHeldProp.AXE_KULHADI,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_beanie_plaid_axe", name = "Red-Beanie Axe", roleTag = "Worker", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_beanie_plaid_axe", skinColorHex = 0xFFE6B28D, shirtColorHex = 0xFFDC2626,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFF991B1B, accentColorHex = 0xFF7F1D1D,
        hairStyle = HairStyle.WINTER_BEANIE, outfit = CharacterOutfit.CHECK_SHIRT,
        footwearStyle = FootwearStyle.BOOTS, hasBeard = true, handProp = HandHeldProp.AXE_KULHADI,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_afro_striped_girl", name = "Afro Striped Skirt", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_afro_striped_girl", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFFFFF8E1,
        pantsColorHex = 0xFF1F2937, hairColorHex = 0xFF1C1917, accentColorHex = 0xFF78350F,
        hairStyle = HairStyle.AFRO_CURLS, outfit = CharacterOutfit.PARTY_DRESS,
        bodyBuild = BodyBuild.SLIM, hasCheekBlush = true, handProp = HandHeldProp.THAILA_BAG,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_red_ponytail_heroine", name = "Crimson Cape Girl", roleTag = "Hero", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_red_ponytail_heroine", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFFDC2626,
        pantsColorHex = 0xFF991B1B, hairColorHex = 0xFF292524, accentColorHex = 0xFF1D4ED8,
        shoeColorHex = 0xFF1E293B, hairStyle = HairStyle.SUPERHERO_MASK, outfit = CharacterOutfit.HERO_CAPE_SUIT,
        footwearStyle = FootwearStyle.BOOTS, bodyBuild = BodyBuild.SLIM,
      ),
    ),

    // ===== Row 4 (16) =====
    BuiltInCharacterPreset(
      id = "cute_pony_brown_girl", name = "Brown Stripe Girl", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_pony_brown_girl", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF2563EB, hairColorHex = 0xFF78350F, accentColorHex = 0xFF78350F,
        hairStyle = HairStyle.PONYTAIL, outfit = CharacterOutfit.STRIPED_TEE,
        bodyBuild = BodyBuild.SLIM, hasCheekBlush = true, handProp = HandHeldProp.THAILA_BAG,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_ginger_aqua_boy", name = "Ginger Aqua Boy", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_ginger_aqua_boy", skinColorHex = 0xFFF5C9A8, shirtColorHex = 0xFF38BDF8,
        pantsColorHex = 0xFF1E40AF, hairColorHex = 0xFFD84315, accentColorHex = 0xFF0369A1,
        hairStyle = HairStyle.MESSY_KID, outfit = CharacterOutfit.STRIPED_TEE, bodyBuild = BodyBuild.KID,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_ginger_shades_kid", name = "Ginger Shades Kid", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_ginger_shades_kid", skinColorHex = 0xFFF5C9A8, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF1E3A8A, hairColorHex = 0xFFEA580C, accentColorHex = 0xFF0F172A,
        hairStyle = HairStyle.MESSY_KID, outfit = CharacterOutfit.TSHIRT_SHORTS,
        bodyBuild = BodyBuild.KID, hasSunglasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_mustard_dad_satchel", name = "Mustard Dad Bag", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_mustard_dad_satchel", skinColorHex = 0xFFEEC09B, shirtColorHex = 0xFFEAB308,
        pantsColorHex = 0xFF581C87, hairColorHex = 0xFF4E342E, accentColorHex = 0xFF78350F,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.CASUAL,
        hasMoustache = true, handProp = HandHeldProp.THAILA_BAG,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_beanie_specs_kid", name = "Blue Beanie Specs", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_beanie_specs_kid", skinColorHex = 0xFFF3C6A5, shirtColorHex = 0xFF67E8F9,
        pantsColorHex = 0xFF1E3A8A, hairColorHex = 0xFF0284C7, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.WINTER_BEANIE, outfit = CharacterOutfit.CASUAL,
        bodyBuild = BodyBuild.KID, hasGlasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_auburn_lady_doctor", name = "Auburn Lady Doctor", roleTag = "Doctor", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_auburn_lady_doctor", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF334155, hairColorHex = 0xFF9A3412, accentColorHex = 0xFF0EA5E9,
        hairStyle = HairStyle.FLUFFY_BOB, outfit = CharacterOutfit.DOCTOR_COAT,
        bodyBuild = BodyBuild.SLIM, hasCheekBlush = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_yellow_blue_kid", name = "Yellow Skirt Girl", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_yellow_blue_kid", skinColorHex = 0xFFF6D0B4, shirtColorHex = 0xFFFACC15,
        pantsColorHex = 0xFF2563EB, hairColorHex = 0xFFD97706, accentColorHex = 0xFF2563EB,
        hairStyle = HairStyle.PONYTAIL, outfit = CharacterOutfit.FROCK_DRESS,
        bodyBuild = BodyBuild.KID, hasCheekBlush = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_mad_scientist", name = "Mad Scientist", roleTag = "Scientist", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_mad_scientist", skinColorHex = 0xFFF3C6A5, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF334155, hairColorHex = 0xFFB91C1C, accentColorHex = 0xFF06B6D4,
        hairStyle = HairStyle.SCIENTIST_WILD, outfit = CharacterOutfit.DOCTOR_COAT,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_grumpy_farmer", name = "Grumpy Farmer", roleTag = "Farmer", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_grumpy_farmer", skinColorHex = 0xFFEEC09B, shirtColorHex = 0xFF16A34A,
        pantsColorHex = 0xFF15803D, hairColorHex = 0xFF5D4037, accentColorHex = 0xFF3E2723,
        hairStyle = HairStyle.COWBOY_HAT, outfit = CharacterOutfit.MECHANIC_DUNGAREE,
        handProp = HandHeldProp.SPEAR_BHALA,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_pediatrician_doctor", name = "Specs Doctor", roleTag = "Doctor", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_pediatrician_doctor", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFFFACC15, accentColorHex = 0xFF38BDF8,
        hairStyle = HairStyle.SIDE_PART, outfit = CharacterOutfit.DOCTOR_COAT, hasGlasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_silver_knight", name = "Silver Knight", roleTag = "Knight", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_silver_knight", skinColorHex = 0xFFE6B28D, shirtColorHex = 0xFFCBD5E1,
        pantsColorHex = 0xFF64748B, hairColorHex = 0xFFCBD5E1, accentColorHex = 0xFFDC2626,
        shoeColorHex = 0xFF475569, hairStyle = HairStyle.KNIGHT_HELMET, outfit = CharacterOutfit.KNIGHT_ARMOR,
        footwearStyle = FootwearStyle.BOOTS, bodyBuild = BodyBuild.MUSCULAR, handProp = HandHeldProp.TALWAR_SWORD,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_happy_woodcutter", name = "Happy Woodcutter", roleTag = "Worker", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_happy_woodcutter", skinColorHex = 0xFFE6B28D, shirtColorHex = 0xFF10B981,
        pantsColorHex = 0xFF1D4ED8, hairColorHex = 0xFF991B1B, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.WINTER_BEANIE, outfit = CharacterOutfit.CHECK_SHIRT,
        hasMoustache = true, bodyBuild = BodyBuild.MUSCULAR, handProp = HandHeldProp.AXE_KULHADI,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_ginger_priest", name = "Priest Father", roleTag = "Priest", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_ginger_priest", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFF1C1917,
        pantsColorHex = 0xFF1C1917, hairColorHex = 0xFFD97706, accentColorHex = 0xFFFACC15,
        hairStyle = HairStyle.SHORT_CROP, outfit = CharacterOutfit.PRIEST_CASSOCK, hasGlasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_afro_denim_girl", name = "Afro Jeans Girl", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_afro_denim_girl", skinColorHex = 0xFFF3C6A5, shirtColorHex = 0xFF1E293B,
        pantsColorHex = 0xFF2563EB, hairColorHex = 0xFF1C1917, accentColorHex = 0xFFD97706,
        hairStyle = HairStyle.AFRO_CURLS, outfit = CharacterOutfit.CASUAL,
        bodyBuild = BodyBuild.SLIM, handProp = HandHeldProp.THAILA_BAG,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_barista_boy", name = "Cafe Barista", roleTag = "Chef", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_barista_boy", skinColorHex = 0xFFEEC09B, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFF1C1917, accentColorHex = 0xFF78350F,
        hairStyle = HairStyle.AFRO_CURLS, outfit = CharacterOutfit.CAFE_APRON,
        hasBeard = true, handProp = HandHeldProp.CHAI_CUP,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_brown_jacket_ginger", name = "Tan Jacket Ginger", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_brown_jacket_ginger", skinColorHex = 0xFFF5C9A8, shirtColorHex = 0xFFA16207,
        pantsColorHex = 0xFF1C1917, hairColorHex = 0xFFEA580C, accentColorHex = 0xFFEA580C,
        hairStyle = HairStyle.MESSY_TOUSLED, outfit = CharacterOutfit.DENIM_JACKET,
      ),
    ),

    // ===== Row 5 (14) =====
    BuiltInCharacterPreset(
      id = "cute_pony_white_jeans", name = "White Tee Bag Girl", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_pony_white_jeans", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF60A5FA, hairColorHex = 0xFF78350F, accentColorHex = 0xFFD97706,
        hairStyle = HairStyle.PONYTAIL, outfit = CharacterOutfit.CASUAL,
        bodyBuild = BodyBuild.SLIM, hasCheekBlush = true, handProp = HandHeldProp.THAILA_BAG,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_trench_detective", name = "Trench Detective", roleTag = "Detective", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_trench_detective", skinColorHex = 0xFFE6B28D, shirtColorHex = 0xFF78716C,
        pantsColorHex = 0xFF292524, hairColorHex = 0xFF475569, accentColorHex = 0xFF57534E,
        hairStyle = HairStyle.SWEPT_SIDE_HAIR, outfit = CharacterOutfit.TRENCHCOAT, hasBeard = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_purple_jester", name = "Purple Jester", roleTag = "Jester", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_purple_jester", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFF7E22CE,
        pantsColorHex = 0xFF4C1D95, hairColorHex = 0xFF7E22CE, accentColorHex = 0xFFFACC15,
        shoeColorHex = 0xFF7E22CE, hairStyle = HairStyle.JESTER_HAT, outfit = CharacterOutfit.JESTER_MOTLEY,
        footwearStyle = FootwearStyle.BOOTS,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_blonde_purple_reporter", name = "Blonde Mic Host", roleTag = "Reporter", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_blonde_purple_reporter", skinColorHex = 0xFFF6D0B4, shirtColorHex = 0xFF7E22CE,
        pantsColorHex = 0xFFFACC15, hairColorHex = 0xFFFACC15, accentColorHex = 0xFFF8FAFC,
        hairStyle = HairStyle.FLUFFY_BOB, outfit = CharacterOutfit.BLAZER_SKIRT,
        bodyBuild = BodyBuild.SLIM, hasCheekBlush = true, handProp = HandHeldProp.MICROPHONE,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_hero_kid_blue", name = "Mask Suit Kid", roleTag = "Hero", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_hero_kid_blue", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFFDC2626,
        pantsColorHex = 0xFF1D4ED8, hairColorHex = 0xFF6D4C41, accentColorHex = 0xFFFACC15,
        shoeColorHex = 0xFFDC2626, hairStyle = HairStyle.SUPERHERO_MASK, outfit = CharacterOutfit.HERO_CAPE_SUIT,
        footwearStyle = FootwearStyle.BOOTS, bodyBuild = BodyBuild.KID,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_cave_torch", name = "Cave Torch Kid", roleTag = "Caveman", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_cave_torch", skinColorHex = 0xFFE6B28D, shirtColorHex = 0xFFF97316,
        pantsColorHex = 0xFFF97316, hairColorHex = 0xFF5D4037, accentColorHex = 0xFF78350F,
        hairStyle = HairStyle.CAVEMAN_SHAG, outfit = CharacterOutfit.CAVEMAN_PELT,
        footwearStyle = FootwearStyle.BAREFOOT, bodyBuild = BodyBuild.KID, handProp = HandHeldProp.WOOD_CLUB,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_pink_stripe_girl", name = "Pink Stripe Pony", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_pink_stripe_girl", skinColorHex = 0xFFF6D0B4, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF93C5FD, hairColorHex = 0xFFFACC15, accentColorHex = 0xFFF472B6,
        hairStyle = HairStyle.PONYTAIL, outfit = CharacterOutfit.STRIPED_TEE,
        bodyBuild = BodyBuild.SLIM, hasCheekBlush = true, handProp = HandHeldProp.THAILA_BAG,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_cavegirl_club", name = "Cavegirl Club", roleTag = "Caveman", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_cavegirl_club", skinColorHex = 0xFFB47852, shirtColorHex = 0xFFD97706,
        pantsColorHex = 0xFF92400E, hairColorHex = 0xFF451A03, accentColorHex = 0xFF451A03,
        hairStyle = HairStyle.AFRO_CURLS, outfit = CharacterOutfit.CAVEMAN_PELT,
        footwearStyle = FootwearStyle.BAREFOOT, bodyBuild = BodyBuild.KID, handProp = HandHeldProp.WOOD_CLUB,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_red_selfie_boy", name = "Red Tee Selfie", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_red_selfie_boy", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFFDC2626,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFFD97706, accentColorHex = 0xFFDC2626,
        hairStyle = HairStyle.SHORT_CROP, outfit = CharacterOutfit.TSHIRT_SHORTS,
        bodyBuild = BodyBuild.KID, handProp = HandHeldProp.PHONE_MOBILE,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_auburn_lab_guy", name = "Auburn Lab Doctor", roleTag = "Doctor", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_auburn_lab_guy", skinColorHex = 0xFFF3C6A5, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF3B82F6, hairColorHex = 0xFF9A3412, accentColorHex = 0xFF38BDF8,
        hairStyle = HairStyle.MESSY_TOUSLED, outfit = CharacterOutfit.DOCTOR_COAT,
        hasGlasses = true, handProp = HandHeldProp.KITAB_BOOK,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_nerd_shorts_kid", name = "Specs Shorts Kid", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_nerd_shorts_kid", skinColorHex = 0xFFF3C6A5, shirtColorHex = 0xFFF8FAFC,
        pantsColorHex = 0xFF1E3A8A, hairColorHex = 0xFF292524, accentColorHex = 0xFF111827,
        hairStyle = HairStyle.MESSY_KID, outfit = CharacterOutfit.TSHIRT_SHORTS,
        bodyBuild = BodyBuild.KID, hasGlasses = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_blonde_violet_lady", name = "Blonde Violet Lady", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_blonde_violet_lady", skinColorHex = 0xFFF6D0B4, shirtColorHex = 0xFF7E22CE,
        pantsColorHex = 0xFF1E293B, hairColorHex = 0xFFFACC15, accentColorHex = 0xFFF8FAFC,
        hairStyle = HairStyle.FLUFFY_BOB, outfit = CharacterOutfit.BLAZER_SKIRT,
        bodyBuild = BodyBuild.SLIM, hasCheekBlush = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_pastel_jester", name = "Pastel Clown Jester", roleTag = "Jester", isProfessional = true, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_pastel_jester", skinColorHex = 0xFFF5CBA7, shirtColorHex = 0xFF38BDF8,
        pantsColorHex = 0xFFF472B6, hairColorHex = 0xFF38BDF8, accentColorHex = 0xFFF472B6,
        shoeColorHex = 0xFFF472B6, hairStyle = HairStyle.JESTER_HAT, outfit = CharacterOutfit.JESTER_MOTLEY,
        footwearStyle = FootwearStyle.BOOTS, hasCheekBlush = true,
      ),
    ),
    BuiltInCharacterPreset(
      id = "cute_afro_redstripe_girl", name = "Afro Red-Stripe Girl", roleTag = "Cute", isProfessional = false, category = CharacterCategory.CUTE,
      style = CharacterRigStyle(
        presetId = "cute_afro_redstripe_girl", skinColorHex = 0xFFF3C6A5, shirtColorHex = 0xFF9F1239,
        pantsColorHex = 0xFF450A0A, hairColorHex = 0xFF1C1917, accentColorHex = 0xFFF8FAFC,
        hairStyle = HairStyle.AFRO_CURLS, outfit = CharacterOutfit.STRIPED_TEE,
        bodyBuild = BodyBuild.SLIM, hasCheekBlush = true, handProp = HandHeldProp.THAILA_BAG,
      ),
    ),
  )
}
