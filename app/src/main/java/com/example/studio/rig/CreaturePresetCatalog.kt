package com.example.studio.rig

import com.example.studio.model.BodyBuild
import com.example.studio.model.CharacterCategory
import com.example.studio.model.CharacterRigStyle
import com.example.studio.model.CreatureSpecies
import com.example.studio.model.RigBodyForm

/**
 * 80 built-in animated rigged creature presets:
 * - 20 Jungli Janwar (Wild Animals)
 * - 20 Paaltu Janwar / Pashu (Domestic & Farm Animals)
 * - 20 Pakshi (Birds)
 * - 20 Kida Makode (Insects & Bugs)
 */
object CreaturePresetCatalog {
  val presets: List<BuiltInCharacterPreset> = listOf(
    // ===== 10 Jungli Janwar (Wild Animals) =====
    BuiltInCharacterPreset(
      id = "wild_lion", name = "Sher (Lion)", roleTag = "Wild Jungle", isProfessional = false, category = CharacterCategory.WILD_ANIMALS,
      style = CharacterRigStyle(
        presetId = "wild_lion", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.LION,
        skinColorHex = 0xFFF59E0B, shirtColorHex = 0xFFFEF3C7, pantsColorHex = 0xFFD97706,
        hairColorHex = 0xFF78350F, accentColorHex = 0xFF451A03, shoeColorHex = 0xFF451A03,
        bodyBuild = BodyBuild.MUSCULAR, heightFactor = 0.96f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "wild_tiger", name = "Bagh (Tiger)", roleTag = "Wild Jungle", isProfessional = false, category = CharacterCategory.WILD_ANIMALS,
      style = CharacterRigStyle(
        presetId = "wild_tiger", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.TIGER,
        skinColorHex = 0xFFF97316, shirtColorHex = 0xFFF8FAFC, pantsColorHex = 0xFFEA580C,
        hairColorHex = 0xFF18181B, accentColorHex = 0xFF18181B, shoeColorHex = 0xFF1C1917,
        bodyBuild = BodyBuild.MUSCULAR, heightFactor = 0.95f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "wild_elephant", name = "Hathi (Elephant)", roleTag = "Wild Jungle", isProfessional = false, category = CharacterCategory.WILD_ANIMALS,
      style = CharacterRigStyle(
        presetId = "wild_elephant", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.ELEPHANT,
        skinColorHex = 0xFF64748B, shirtColorHex = 0xFF94A3B8, pantsColorHex = 0xFF475569,
        hairColorHex = 0xFF334155, accentColorHex = 0xFFF472B6, shoeColorHex = 0xFF475569,
        bodyBuild = BodyBuild.HEAVY, heightFactor = 1.22f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "wild_bear", name = "Bhalu (Bear)", roleTag = "Wild Jungle", isProfessional = false, category = CharacterCategory.WILD_ANIMALS,
      style = CharacterRigStyle(
        presetId = "wild_bear", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.BEAR,
        skinColorHex = 0xFF78350F, shirtColorHex = 0xFFB45309, pantsColorHex = 0xFF451A03,
        hairColorHex = 0xFF451A03, accentColorHex = 0xFF1C1917, shoeColorHex = 0xFF292524,
        bodyBuild = BodyBuild.HEAVY, heightFactor = 1.02f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "wild_wolf", name = "Bhediya (Wolf)", roleTag = "Wild Jungle", isProfessional = false, category = CharacterCategory.WILD_ANIMALS,
      style = CharacterRigStyle(
        presetId = "wild_wolf", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.WOLF,
        skinColorHex = 0xFF6B7280, shirtColorHex = 0xFFE5E7EB, pantsColorHex = 0xFF4B5563,
        hairColorHex = 0xFF374151, accentColorHex = 0xFF111827, shoeColorHex = 0xFF1F2937,
        heightFactor = 0.88f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "wild_fox", name = "Lomdi (Fox)", roleTag = "Wild Jungle", isProfessional = false, category = CharacterCategory.WILD_ANIMALS,
      style = CharacterRigStyle(
        presetId = "wild_fox", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.FOX,
        skinColorHex = 0xFFEA580C, shirtColorHex = 0xFFFFFBEB, pantsColorHex = 0xFFC2410C,
        hairColorHex = 0xFFF8FAFC, accentColorHex = 0xFF1C1917, shoeColorHex = 0xFF1C1917,
        bodyBuild = BodyBuild.SLIM, heightFactor = 0.78f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "wild_deer", name = "Hiran (Deer)", roleTag = "Wild Jungle", isProfessional = false, category = CharacterCategory.WILD_ANIMALS,
      style = CharacterRigStyle(
        presetId = "wild_deer", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.DEER,
        skinColorHex = 0xFFD97706, shirtColorHex = 0xFFFEF3C7, pantsColorHex = 0xFFB45309,
        hairColorHex = 0xFF78350F, accentColorHex = 0xFF1C1917, shoeColorHex = 0xFF292524,
        bodyBuild = BodyBuild.SLIM, heightFactor = 0.94f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "wild_monkey", name = "Bandar (Monkey)", roleTag = "Wild Jungle", isProfessional = false, category = CharacterCategory.WILD_ANIMALS,
      style = CharacterRigStyle(
        presetId = "wild_monkey", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.MONKEY,
        skinColorHex = 0xFF92400E, shirtColorHex = 0xFFFDE68A, pantsColorHex = 0xFF78350F,
        hairColorHex = 0xFF451A03, accentColorHex = 0xFF1C1917, shoeColorHex = 0xFF78350F,
        bodyBuild = BodyBuild.SLIM, heightFactor = 0.80f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "wild_zebra", name = "Zebra", roleTag = "Wild Jungle", isProfessional = false, category = CharacterCategory.WILD_ANIMALS,
      style = CharacterRigStyle(
        presetId = "wild_zebra", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.ZEBRA,
        skinColorHex = 0xFFF8FAFC, shirtColorHex = 0xFFE2E8F0, pantsColorHex = 0xFF0F172A,
        hairColorHex = 0xFF0F172A, accentColorHex = 0xFF0F172A, shoeColorHex = 0xFF1E293B,
        heightFactor = 0.98f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "wild_giraffe", name = "Giraffe", roleTag = "Wild Jungle", isProfessional = false, category = CharacterCategory.WILD_ANIMALS,
      style = CharacterRigStyle(
        presetId = "wild_giraffe", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.GIRAFFE,
        skinColorHex = 0xFFFBBF24, shirtColorHex = 0xFFFEF3C7, pantsColorHex = 0xFFD97706,
        hairColorHex = 0xFF78350F, accentColorHex = 0xFF92400E, shoeColorHex = 0xFF451A03,
        bodyBuild = BodyBuild.SLIM, heightFactor = 1.24f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "wild_cheetah", name = "Cheetah (Chita)", roleTag = "Wild Jungle", isProfessional = false, category = CharacterCategory.WILD_ANIMALS,
      style = CharacterRigStyle(
        presetId = "wild_cheetah", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.CHEETAH,
        skinColorHex = 0xFFFBBF24, shirtColorHex = 0xFFFEF3C7, pantsColorHex = 0xFFD97706,
        hairColorHex = 0xFF18181B, accentColorHex = 0xFF18181B, shoeColorHex = 0xFF78350F,
        bodyBuild = BodyBuild.SLIM, heightFactor = 0.90f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "wild_leopard", name = "Tendua (Leopard)", roleTag = "Wild Jungle", isProfessional = false, category = CharacterCategory.WILD_ANIMALS,
      style = CharacterRigStyle(
        presetId = "wild_leopard", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.LEOPARD,
        skinColorHex = 0xFFF59E0B, shirtColorHex = 0xFFFEF3C7, pantsColorHex = 0xFFB45309,
        hairColorHex = 0xFF1C1917, accentColorHex = 0xFF451A03, shoeColorHex = 0xFF451A03,
        bodyBuild = BodyBuild.MUSCULAR, heightFactor = 0.92f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "wild_rhino", name = "Gainda (Rhino)", roleTag = "Wild Jungle", isProfessional = false, category = CharacterCategory.WILD_ANIMALS,
      style = CharacterRigStyle(
        presetId = "wild_rhino", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.RHINO,
        skinColorHex = 0xFF64748B, shirtColorHex = 0xFF94A3B8, pantsColorHex = 0xFF475569,
        hairColorHex = 0xFFE2E8F0, accentColorHex = 0xFF334155, shoeColorHex = 0xFF334155,
        bodyBuild = BodyBuild.HEAVY, heightFactor = 1.08f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "wild_hippo", name = "Hippo (Dariyai Ghoda)", roleTag = "Wild Jungle", isProfessional = false, category = CharacterCategory.WILD_ANIMALS,
      style = CharacterRigStyle(
        presetId = "wild_hippo", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.HIPPO,
        skinColorHex = 0xFF8B5CF6, shirtColorHex = 0xFFC4B5FD, pantsColorHex = 0xFF6D28D9,
        hairColorHex = 0xFF4C1D95, accentColorHex = 0xFFF472B6, shoeColorHex = 0xFF5B21B6,
        bodyBuild = BodyBuild.HEAVY, heightFactor = 1.06f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "wild_panda", name = "Panda", roleTag = "Wild Jungle", isProfessional = false, category = CharacterCategory.WILD_ANIMALS,
      style = CharacterRigStyle(
        presetId = "wild_panda", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.PANDA,
        skinColorHex = 0xFFF8FAFC, shirtColorHex = 0xFFFFFFFF, pantsColorHex = 0xFF18181B,
        hairColorHex = 0xFF18181B, accentColorHex = 0xFF18181B, shoeColorHex = 0xFF18181B,
        bodyBuild = BodyBuild.HEAVY, heightFactor = 0.88f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "wild_kangaroo", name = "Kangaroo", roleTag = "Wild Jungle", isProfessional = false, category = CharacterCategory.WILD_ANIMALS,
      style = CharacterRigStyle(
        presetId = "wild_kangaroo", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.KANGAROO,
        skinColorHex = 0xFFD97706, shirtColorHex = 0xFFFEF3C7, pantsColorHex = 0xFFB45309,
        hairColorHex = 0xFF78350F, accentColorHex = 0xFF92400E, shoeColorHex = 0xFF78350F,
        bodyBuild = BodyBuild.SLIM, heightFactor = 0.96f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "wild_gorilla", name = "Gorilla", roleTag = "Wild Jungle", isProfessional = false, category = CharacterCategory.WILD_ANIMALS,
      style = CharacterRigStyle(
        presetId = "wild_gorilla", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.GORILLA,
        skinColorHex = 0xFF27272A, shirtColorHex = 0xFF52525B, pantsColorHex = 0xFF18181B,
        hairColorHex = 0xFF09090B, accentColorHex = 0xFF3F3F46, shoeColorHex = 0xFF18181B,
        bodyBuild = BodyBuild.MUSCULAR, heightFactor = 1.02f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "wild_hyena", name = "Lakkadbaggha (Hyena)", roleTag = "Wild Jungle", isProfessional = false, category = CharacterCategory.WILD_ANIMALS,
      style = CharacterRigStyle(
        presetId = "wild_hyena", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.HYENA,
        skinColorHex = 0xFFA16207, shirtColorHex = 0xFFFEF08A, pantsColorHex = 0xFF713F12,
        hairColorHex = 0xFF422006, accentColorHex = 0xFF1C1917, shoeColorHex = 0xFF422006,
        heightFactor = 0.88f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "wild_wildboar", name = "Jungli Suar (Boar)", roleTag = "Wild Jungle", isProfessional = false, category = CharacterCategory.WILD_ANIMALS,
      style = CharacterRigStyle(
        presetId = "wild_wildboar", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.BOAR,
        skinColorHex = 0xFF57534E, shirtColorHex = 0xFF78716C, pantsColorHex = 0xFF44403C,
        hairColorHex = 0xFFF8FAFC, accentColorHex = 0xFF292524, shoeColorHex = 0xFF1C1917,
        bodyBuild = BodyBuild.HEAVY, heightFactor = 0.84f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "wild_crocodile", name = "Magarmach (Crocodile)", roleTag = "Wild Jungle", isProfessional = false, category = CharacterCategory.WILD_ANIMALS,
      style = CharacterRigStyle(
        presetId = "wild_crocodile", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.CROCODILE,
        skinColorHex = 0xFF15803D, shirtColorHex = 0xFFFEF08A, pantsColorHex = 0xFF166534,
        hairColorHex = 0xFF14532D, accentColorHex = 0xFF16A34A, shoeColorHex = 0xFF14532D,
        bodyBuild = BodyBuild.HEAVY, heightFactor = 0.86f,
      ),
    ),

    // ===== 10 Paaltu Janwar / Pashu (Domestic & Farm Animals) =====
    BuiltInCharacterPreset(
      id = "dom_cow", name = "Gaay (Cow)", roleTag = "Paaltu Pashu", isProfessional = false, category = CharacterCategory.DOMESTIC_ANIMALS,
      style = CharacterRigStyle(
        presetId = "dom_cow", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.COW,
        skinColorHex = 0xFFF8FAFC, shirtColorHex = 0xFFFFEDD5, pantsColorHex = 0xFF451A03,
        hairColorHex = 0xFF78350F, accentColorHex = 0xFFFB7185, shoeColorHex = 0xFF1E293B,
        bodyBuild = BodyBuild.HEAVY, heightFactor = 0.98f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dom_buffalo", name = "Bhains (Buffalo)", roleTag = "Paaltu Pashu", isProfessional = false, category = CharacterCategory.DOMESTIC_ANIMALS,
      style = CharacterRigStyle(
        presetId = "dom_buffalo", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.BUFFALO,
        skinColorHex = 0xFF334155, shirtColorHex = 0xFF475569, pantsColorHex = 0xFF1E293B,
        hairColorHex = 0xFF0F172A, accentColorHex = 0xFF1E293B, shoeColorHex = 0xFF0F172A,
        bodyBuild = BodyBuild.HEAVY, heightFactor = 1.00f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dom_dog", name = "Kutta (Dog)", roleTag = "Paaltu Pet", isProfessional = false, category = CharacterCategory.DOMESTIC_ANIMALS,
      style = CharacterRigStyle(
        presetId = "dom_dog", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.DOG,
        skinColorHex = 0xFFD97706, shirtColorHex = 0xFFFEF3C7, pantsColorHex = 0xFFB45309,
        hairColorHex = 0xFF78350F, accentColorHex = 0xFF1C1917, shoeColorHex = 0xFF451A03,
        heightFactor = 0.78f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dom_cat", name = "Billi (Cat)", roleTag = "Paaltu Pet", isProfessional = false, category = CharacterCategory.DOMESTIC_ANIMALS,
      style = CharacterRigStyle(
        presetId = "dom_cat", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.CAT,
        skinColorHex = 0xFFFDBA74, shirtColorHex = 0xFFFFFFFF, pantsColorHex = 0xFFFB923C,
        hairColorHex = 0xFFEA580C, accentColorHex = 0xFFF472B6, shoeColorHex = 0xFFFFFFFF,
        bodyBuild = BodyBuild.SLIM, heightFactor = 0.72f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dom_horse", name = "Ghoda (Horse)", roleTag = "Paaltu Pashu", isProfessional = false, category = CharacterCategory.DOMESTIC_ANIMALS,
      style = CharacterRigStyle(
        presetId = "dom_horse", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.HORSE,
        skinColorHex = 0xFF92400E, shirtColorHex = 0xFFB45309, pantsColorHex = 0xFF78350F,
        hairColorHex = 0xFF1C1917, accentColorHex = 0xFF1C1917, shoeColorHex = 0xFF0F172A,
        bodyBuild = BodyBuild.MUSCULAR, heightFactor = 1.04f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dom_goat", name = "Bakri (Goat)", roleTag = "Paaltu Pashu", isProfessional = false, category = CharacterCategory.DOMESTIC_ANIMALS,
      style = CharacterRigStyle(
        presetId = "dom_goat", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.GOAT,
        skinColorHex = 0xFFE2E8F0, shirtColorHex = 0xFFFFFFFF, pantsColorHex = 0xFF94A3B8,
        hairColorHex = 0xFF475569, accentColorHex = 0xFFFB7185, shoeColorHex = 0xFF1E293B,
        bodyBuild = BodyBuild.SLIM, heightFactor = 0.80f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dom_ox", name = "Bail (Ox/Bull)", roleTag = "Paaltu Pashu", isProfessional = false, category = CharacterCategory.DOMESTIC_ANIMALS,
      style = CharacterRigStyle(
        presetId = "dom_ox", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.OX,
        skinColorHex = 0xFFB45309, shirtColorHex = 0xFFFDE68A, pantsColorHex = 0xFF92400E,
        hairColorHex = 0xFFE2E8F0, accentColorHex = 0xFF1C1917, shoeColorHex = 0xFF1C1917,
        bodyBuild = BodyBuild.MUSCULAR, heightFactor = 1.00f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dom_camel", name = "Oont (Camel)", roleTag = "Paaltu Pashu", isProfessional = false, category = CharacterCategory.DOMESTIC_ANIMALS,
      style = CharacterRigStyle(
        presetId = "dom_camel", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.CAMEL,
        skinColorHex = 0xFFEAB308, shirtColorHex = 0xFFFEF08A, pantsColorHex = 0xFFCA8A04,
        hairColorHex = 0xFF78350F, accentColorHex = 0xFF451A03, shoeColorHex = 0xFF78350F,
        heightFactor = 1.15f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dom_sheep", name = "Bhed (Sheep)", roleTag = "Paaltu Pashu", isProfessional = false, category = CharacterCategory.DOMESTIC_ANIMALS,
      style = CharacterRigStyle(
        presetId = "dom_sheep", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.SHEEP,
        skinColorHex = 0xFFF8FAFC, shirtColorHex = 0xFFF1F5F9, pantsColorHex = 0xFF334155,
        hairColorHex = 0xFF1E293B, accentColorHex = 0xFFF472B6, shoeColorHex = 0xFF1E293B,
        bodyBuild = BodyBuild.HEAVY, heightFactor = 0.82f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dom_rabbit", name = "Khargosh (Rabbit)", roleTag = "Paaltu Pet", isProfessional = false, category = CharacterCategory.DOMESTIC_ANIMALS,
      style = CharacterRigStyle(
        presetId = "dom_rabbit", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.RABBIT,
        skinColorHex = 0xFFF8FAFC, shirtColorHex = 0xFFFFFFFF, pantsColorHex = 0xFFE2E8F0,
        hairColorHex = 0xFFE2E8F0, accentColorHex = 0xFFF472B6, shoeColorHex = 0xFFCBD5E1,
        bodyBuild = BodyBuild.KID, heightFactor = 0.70f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dom_donkey", name = "Gadha (Donkey)", roleTag = "Paaltu Pashu", isProfessional = false, category = CharacterCategory.DOMESTIC_ANIMALS,
      style = CharacterRigStyle(
        presetId = "dom_donkey", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.DONKEY,
        skinColorHex = 0xFF94A3B8, shirtColorHex = 0xFFE2E8F0, pantsColorHex = 0xFF64748B,
        hairColorHex = 0xFF334155, accentColorHex = 0xFF475569, shoeColorHex = 0xFF1E293B,
        heightFactor = 0.90f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dom_pig", name = "Suar (Pig)", roleTag = "Paaltu Pashu", isProfessional = false, category = CharacterCategory.DOMESTIC_ANIMALS,
      style = CharacterRigStyle(
        presetId = "dom_pig", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.PIG,
        skinColorHex = 0xFFF9A8D4, shirtColorHex = 0xFFFCE7F3, pantsColorHex = 0xFFF472B6,
        hairColorHex = 0xFFEC4899, accentColorHex = 0xFFBE185D, shoeColorHex = 0xFF831843,
        bodyBuild = BodyBuild.HEAVY, heightFactor = 0.80f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dom_puppy", name = "Pilla (Puppy)", roleTag = "Paaltu Pet", isProfessional = false, category = CharacterCategory.DOMESTIC_ANIMALS,
      style = CharacterRigStyle(
        presetId = "dom_puppy", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.PUPPY,
        skinColorHex = 0xFFFBBF24, shirtColorHex = 0xFFFEF3C7, pantsColorHex = 0xFFD97706,
        hairColorHex = 0xFF92400E, accentColorHex = 0xFFEF4444, shoeColorHex = 0xFF78350F,
        bodyBuild = BodyBuild.KID, heightFactor = 0.66f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dom_kitten", name = "Billi Baccha (Kitten)", roleTag = "Paaltu Pet", isProfessional = false, category = CharacterCategory.DOMESTIC_ANIMALS,
      style = CharacterRigStyle(
        presetId = "dom_kitten", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.KITTEN,
        skinColorHex = 0xFFF1F5F9, shirtColorHex = 0xFFFFFFFF, pantsColorHex = 0xFFE2E8F0,
        hairColorHex = 0xFF94A3B8, accentColorHex = 0xFFF472B6, shoeColorHex = 0xFFFFFFFF,
        bodyBuild = BodyBuild.KID, heightFactor = 0.62f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dom_calf", name = "Bachhda (Calf)", roleTag = "Paaltu Pashu", isProfessional = false, category = CharacterCategory.DOMESTIC_ANIMALS,
      style = CharacterRigStyle(
        presetId = "dom_calf", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.CALF,
        skinColorHex = 0xFFFEF3C7, shirtColorHex = 0xFFFFFFFF, pantsColorHex = 0xFF78350F,
        hairColorHex = 0xFF92400E, accentColorHex = 0xFFFB7185, shoeColorHex = 0xFF451A03,
        bodyBuild = BodyBuild.KID, heightFactor = 0.74f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dom_mule", name = "Khachchar (Mule)", roleTag = "Paaltu Pashu", isProfessional = false, category = CharacterCategory.DOMESTIC_ANIMALS,
      style = CharacterRigStyle(
        presetId = "dom_mule", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.MULE,
        skinColorHex = 0xFFD97706, shirtColorHex = 0xFFFEF3C7, pantsColorHex = 0xFFB45309,
        hairColorHex = 0xFF451A03, accentColorHex = 0xFFF472B6, shoeColorHex = 0xFF292524,
        bodyBuild = BodyBuild.KID, heightFactor = 0.84f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dom_yak", name = "Pahadi Yak", roleTag = "Paaltu Pashu", isProfessional = false, category = CharacterCategory.DOMESTIC_ANIMALS,
      style = CharacterRigStyle(
        presetId = "dom_yak", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.YAK,
        skinColorHex = 0xFF27272A, shirtColorHex = 0xFF3F3F46, pantsColorHex = 0xFF18181B,
        hairColorHex = 0xFFF8FAFC, accentColorHex = 0xFFEF4444, shoeColorHex = 0xFF18181B,
        bodyBuild = BodyBuild.HEAVY, heightFactor = 1.02f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dom_llama", name = "Llama", roleTag = "Paaltu Pashu", isProfessional = false, category = CharacterCategory.DOMESTIC_ANIMALS,
      style = CharacterRigStyle(
        presetId = "dom_llama", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.LLAMA,
        skinColorHex = 0xFFFFFBEB, shirtColorHex = 0xFFFEF3C7, pantsColorHex = 0xFFFDE68A,
        hairColorHex = 0xFFD97706, accentColorHex = 0xFFEC4899, shoeColorHex = 0xFF78350F,
        bodyBuild = BodyBuild.SLIM, heightFactor = 0.98f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dom_hedgehog", name = "Hedgehog (Sahi)", roleTag = "Paaltu Pet", isProfessional = false, category = CharacterCategory.DOMESTIC_ANIMALS,
      style = CharacterRigStyle(
        presetId = "dom_hedgehog", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.HEDGEHOG,
        skinColorHex = 0xFF92400E, shirtColorHex = 0xFFFEF3C7, pantsColorHex = 0xFF78350F,
        hairColorHex = 0xFF451A03, accentColorHex = 0xFFFB7185, shoeColorHex = 0xFF451A03,
        bodyBuild = BodyBuild.KID, heightFactor = 0.68f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "dom_bullock", name = "Safed Bail (Bullock)", roleTag = "Paaltu Pashu", isProfessional = false, category = CharacterCategory.DOMESTIC_ANIMALS,
      style = CharacterRigStyle(
        presetId = "dom_bullock", bodyForm = RigBodyForm.QUADRUPED, creatureSpecies = CreatureSpecies.BULLOCK,
        skinColorHex = 0xFFF8FAFC, shirtColorHex = 0xFFFFFFFF, pantsColorHex = 0xFFCBD5E1,
        hairColorHex = 0xFF475569, accentColorHex = 0xFFEF4444, shoeColorHex = 0xFF1E293B,
        bodyBuild = BodyBuild.MUSCULAR, heightFactor = 1.04f,
      ),
    ),

    // ===== 10 Pakshi (Birds) =====
    BuiltInCharacterPreset(
      id = "bird_peacock", name = "Mor (Peacock)", roleTag = "Pakshi / Bird", isProfessional = false, category = CharacterCategory.BIRDS,
      style = CharacterRigStyle(
        presetId = "bird_peacock", bodyForm = RigBodyForm.BIRD, creatureSpecies = CreatureSpecies.PEACOCK,
        skinColorHex = 0xFF0284C7, shirtColorHex = 0xFF0EA5E9, pantsColorHex = 0xFF10B981,
        hairColorHex = 0xFF1D4ED8, accentColorHex = 0xFFFACC15, shoeColorHex = 0xFF78350F,
        heightFactor = 0.96f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bird_eagle", name = "Baaj (Eagle)", roleTag = "Pakshi / Bird", isProfessional = false, category = CharacterCategory.BIRDS,
      style = CharacterRigStyle(
        presetId = "bird_eagle", bodyForm = RigBodyForm.BIRD, creatureSpecies = CreatureSpecies.EAGLE,
        skinColorHex = 0xFF78350F, shirtColorHex = 0xFFFEF3C7, pantsColorHex = 0xFF451A03,
        hairColorHex = 0xFFF8FAFC, accentColorHex = 0xFFF59E0B, shoeColorHex = 0xFFF59E0B,
        bodyBuild = BodyBuild.MUSCULAR, heightFactor = 0.90f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bird_parrot", name = "Tota (Parrot)", roleTag = "Pakshi / Bird", isProfessional = false, category = CharacterCategory.BIRDS,
      style = CharacterRigStyle(
        presetId = "bird_parrot", bodyForm = RigBodyForm.BIRD, creatureSpecies = CreatureSpecies.PARROT,
        skinColorHex = 0xFF22C55E, shirtColorHex = 0xFF86EFAC, pantsColorHex = 0xFF16A34A,
        hairColorHex = 0xFFEF4444, accentColorHex = 0xFFDC2626, shoeColorHex = 0xFF475569,
        heightFactor = 0.76f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bird_crow", name = "Kauwa (Crow)", roleTag = "Pakshi / Bird", isProfessional = false, category = CharacterCategory.BIRDS,
      style = CharacterRigStyle(
        presetId = "bird_crow", bodyForm = RigBodyForm.BIRD, creatureSpecies = CreatureSpecies.CROW,
        skinColorHex = 0xFF1E293B, shirtColorHex = 0xFF334155, pantsColorHex = 0xFF0F172A,
        hairColorHex = 0xFF0F172A, accentColorHex = 0xFF475569, shoeColorHex = 0xFF334155,
        heightFactor = 0.76f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bird_pigeon", name = "Kabutar (Pigeon)", roleTag = "Pakshi / Bird", isProfessional = false, category = CharacterCategory.BIRDS,
      style = CharacterRigStyle(
        presetId = "bird_pigeon", bodyForm = RigBodyForm.BIRD, creatureSpecies = CreatureSpecies.PIGEON,
        skinColorHex = 0xFF94A3B8, shirtColorHex = 0xFFCBD5E1, pantsColorHex = 0xFF475569,
        hairColorHex = 0xFF64748B, accentColorHex = 0xFF334155, shoeColorHex = 0xFFFB7185,
        heightFactor = 0.74f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bird_sparrow", name = "Chidiya (Sparrow)", roleTag = "Pakshi / Bird", isProfessional = false, category = CharacterCategory.BIRDS,
      style = CharacterRigStyle(
        presetId = "bird_sparrow", bodyForm = RigBodyForm.BIRD, creatureSpecies = CreatureSpecies.SPARROW,
        skinColorHex = 0xFFB45309, shirtColorHex = 0xFFFEF3C7, pantsColorHex = 0xFF78350F,
        hairColorHex = 0xFF78350F, accentColorHex = 0xFFF59E0B, shoeColorHex = 0xFF92400E,
        bodyBuild = BodyBuild.KID, heightFactor = 0.68f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bird_owl", name = "Ullu (Owl)", roleTag = "Pakshi / Bird", isProfessional = false, category = CharacterCategory.BIRDS,
      style = CharacterRigStyle(
        presetId = "bird_owl", bodyForm = RigBodyForm.BIRD, creatureSpecies = CreatureSpecies.OWL,
        skinColorHex = 0xFF92400E, shirtColorHex = 0xFFFEF3C7, pantsColorHex = 0xFF78350F,
        hairColorHex = 0xFF451A03, accentColorHex = 0xFFF59E0B, shoeColorHex = 0xFFF59E0B,
        bodyBuild = BodyBuild.HEAVY, heightFactor = 0.80f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bird_duck", name = "Battakh (Duck)", roleTag = "Pakshi / Bird", isProfessional = false, category = CharacterCategory.BIRDS,
      style = CharacterRigStyle(
        presetId = "bird_duck", bodyForm = RigBodyForm.BIRD, creatureSpecies = CreatureSpecies.DUCK,
        skinColorHex = 0xFFF8FAFC, shirtColorHex = 0xFFFFFFFF, pantsColorHex = 0xFFE2E8F0,
        hairColorHex = 0xFF15803D, accentColorHex = 0xFFF97316, shoeColorHex = 0xFFF97316,
        bodyBuild = BodyBuild.HEAVY, heightFactor = 0.78f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bird_rooster", name = "Murga (Rooster)", roleTag = "Pakshi / Bird", isProfessional = false, category = CharacterCategory.BIRDS,
      style = CharacterRigStyle(
        presetId = "bird_rooster", bodyForm = RigBodyForm.BIRD, creatureSpecies = CreatureSpecies.ROOSTER,
        skinColorHex = 0xFFF8FAFC, shirtColorHex = 0xFFFEF3C7, pantsColorHex = 0xFF15803D,
        hairColorHex = 0xFFDC2626, accentColorHex = 0xFFDC2626, shoeColorHex = 0xFFF59E0B,
        heightFactor = 0.82f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bird_crane", name = "Bagula (Crane)", roleTag = "Pakshi / Bird", isProfessional = false, category = CharacterCategory.BIRDS,
      style = CharacterRigStyle(
        presetId = "bird_crane", bodyForm = RigBodyForm.BIRD, creatureSpecies = CreatureSpecies.CRANE,
        skinColorHex = 0xFFF8FAFC, shirtColorHex = 0xFFFFFFFF, pantsColorHex = 0xFFCBD5E1,
        hairColorHex = 0xFFDC2626, accentColorHex = 0xFFF59E0B, shoeColorHex = 0xFF334155,
        bodyBuild = BodyBuild.SLIM, heightFactor = 1.06f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bird_swan", name = "Hans (Swan)", roleTag = "Pakshi / Bird", isProfessional = false, category = CharacterCategory.BIRDS,
      style = CharacterRigStyle(
        presetId = "bird_swan", bodyForm = RigBodyForm.BIRD, creatureSpecies = CreatureSpecies.SWAN,
        skinColorHex = 0xFFFFFFFF, shirtColorHex = 0xFFF8FAFC, pantsColorHex = 0xFFE2E8F0,
        hairColorHex = 0xFFF97316, accentColorHex = 0xFFF59E0B, shoeColorHex = 0xFFF97316,
        bodyBuild = BodyBuild.SLIM, heightFactor = 0.94f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bird_flamingo", name = "Flamingo", roleTag = "Pakshi / Bird", isProfessional = false, category = CharacterCategory.BIRDS,
      style = CharacterRigStyle(
        presetId = "bird_flamingo", bodyForm = RigBodyForm.BIRD, creatureSpecies = CreatureSpecies.FLAMINGO,
        skinColorHex = 0xFFF472B6, shirtColorHex = 0xFFFBCFE8, pantsColorHex = 0xFFEC4899,
        hairColorHex = 0xFFBE185D, accentColorHex = 0xFF18181B, shoeColorHex = 0xFFFB7185,
        bodyBuild = BodyBuild.SLIM, heightFactor = 1.08f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bird_kingfisher", name = "Kingfisher", roleTag = "Pakshi / Bird", isProfessional = false, category = CharacterCategory.BIRDS,
      style = CharacterRigStyle(
        presetId = "bird_kingfisher", bodyForm = RigBodyForm.BIRD, creatureSpecies = CreatureSpecies.KINGFISHER,
        skinColorHex = 0xFF0EA5E9, shirtColorHex = 0xFFEA580C, pantsColorHex = 0xFF0284C7,
        hairColorHex = 0xFF0369A1, accentColorHex = 0xFF1C1917, shoeColorHex = 0xFFEA580C,
        heightFactor = 0.72f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bird_woodpecker", name = "Kathfodwa (Woodpecker)", roleTag = "Pakshi / Bird", isProfessional = false, category = CharacterCategory.BIRDS,
      style = CharacterRigStyle(
        presetId = "bird_woodpecker", bodyForm = RigBodyForm.BIRD, creatureSpecies = CreatureSpecies.WOODPECKER,
        skinColorHex = 0xFF1E293B, shirtColorHex = 0xFFF8FAFC, pantsColorHex = 0xFF0F172A,
        hairColorHex = 0xFFDC2626, accentColorHex = 0xFFDC2626, shoeColorHex = 0xFF475569,
        heightFactor = 0.76f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bird_vulture", name = "Giddh (Vulture)", roleTag = "Pakshi / Bird", isProfessional = false, category = CharacterCategory.BIRDS,
      style = CharacterRigStyle(
        presetId = "bird_vulture", bodyForm = RigBodyForm.BIRD, creatureSpecies = CreatureSpecies.VULTURE,
        skinColorHex = 0xFF451A03, shirtColorHex = 0xFF78350F, pantsColorHex = 0xFF292524,
        hairColorHex = 0xFFFDA4AF, accentColorHex = 0xFFFEF3C7, shoeColorHex = 0xFF44403C,
        bodyBuild = BodyBuild.MUSCULAR, heightFactor = 0.96f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bird_penguin", name = "Penguin", roleTag = "Pakshi / Bird", isProfessional = false, category = CharacterCategory.BIRDS,
      style = CharacterRigStyle(
        presetId = "bird_penguin", bodyForm = RigBodyForm.BIRD, creatureSpecies = CreatureSpecies.PENGUIN,
        skinColorHex = 0xFF0F172A, shirtColorHex = 0xFFFFFFFF, pantsColorHex = 0xFF1E293B,
        hairColorHex = 0xFF0F172A, accentColorHex = 0xFFF97316, shoeColorHex = 0xFFF97316,
        bodyBuild = BodyBuild.HEAVY, heightFactor = 0.80f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bird_ostrich", name = "Shuturmurg (Ostrich)", roleTag = "Pakshi / Bird", isProfessional = false, category = CharacterCategory.BIRDS,
      style = CharacterRigStyle(
        presetId = "bird_ostrich", bodyForm = RigBodyForm.BIRD, creatureSpecies = CreatureSpecies.OSTRICH,
        skinColorHex = 0xFF1E293B, shirtColorHex = 0xFFFECDD3, pantsColorHex = 0xFFF8FAFC,
        hairColorHex = 0xFFFDA4AF, accentColorHex = 0xFFF59E0B, shoeColorHex = 0xFF94A3B8,
        bodyBuild = BodyBuild.SLIM, heightFactor = 1.15f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bird_dove", name = "Safed Fakhta (Dove)", roleTag = "Pakshi / Bird", isProfessional = false, category = CharacterCategory.BIRDS,
      style = CharacterRigStyle(
        presetId = "bird_dove", bodyForm = RigBodyForm.BIRD, creatureSpecies = CreatureSpecies.DOVE,
        skinColorHex = 0xFFFFFFFF, shirtColorHex = 0xFFF8FAFC, pantsColorHex = 0xFFE2E8F0,
        hairColorHex = 0xFFF1F5F9, accentColorHex = 0xFFF59E0B, shoeColorHex = 0xFFFB7185,
        heightFactor = 0.72f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bird_myna", name = "Myna Bird", roleTag = "Pakshi / Bird", isProfessional = false, category = CharacterCategory.BIRDS,
      style = CharacterRigStyle(
        presetId = "bird_myna", bodyForm = RigBodyForm.BIRD, creatureSpecies = CreatureSpecies.MYNA,
        skinColorHex = 0xFF78350F, shirtColorHex = 0xFF92400E, pantsColorHex = 0xFF1C1917,
        hairColorHex = 0xFF18181B, accentColorHex = 0xFFFACC15, shoeColorHex = 0xFFFACC15,
        heightFactor = 0.72f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bird_koel", name = "Koel (Cuckoo)", roleTag = "Pakshi / Bird", isProfessional = false, category = CharacterCategory.BIRDS,
      style = CharacterRigStyle(
        presetId = "bird_koel", bodyForm = RigBodyForm.BIRD, creatureSpecies = CreatureSpecies.KOEL,
        skinColorHex = 0xFF0F172A, shirtColorHex = 0xFF1E293B, pantsColorHex = 0xFF09090B,
        hairColorHex = 0xFF0F172A, accentColorHex = 0xFFDC2626, shoeColorHex = 0xFF475569,
        heightFactor = 0.74f,
      ),
    ),

    // ===== 10 Kida Makode (Insects & Bugs) =====
    BuiltInCharacterPreset(
      id = "bug_butterfly", name = "Titli (Butterfly)", roleTag = "Kida / Bug", isProfessional = false, category = CharacterCategory.INSECTS,
      style = CharacterRigStyle(
        presetId = "bug_butterfly", bodyForm = RigBodyForm.INSECT, creatureSpecies = CreatureSpecies.BUTTERFLY,
        skinColorHex = 0xFF1E293B, shirtColorHex = 0xFFF97316, pantsColorHex = 0xFFFACC15,
        hairColorHex = 0xFF0F172A, accentColorHex = 0xFF38BDF8, shoeColorHex = 0xFF0F172A,
        bodyBuild = BodyBuild.SLIM, heightFactor = 0.72f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bug_bee", name = "Madhumakkhi (Bee)", roleTag = "Kida / Bug", isProfessional = false, category = CharacterCategory.INSECTS,
      style = CharacterRigStyle(
        presetId = "bug_bee", bodyForm = RigBodyForm.INSECT, creatureSpecies = CreatureSpecies.HONEYBEE,
        skinColorHex = 0xFFFACC15, shirtColorHex = 0xFFE0F2FE, pantsColorHex = 0xFFBAE6FD,
        hairColorHex = 0xFF18181B, accentColorHex = 0xFF18181B, shoeColorHex = 0xFF18181B,
        heightFactor = 0.68f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bug_ant", name = "Chinti (Ant)", roleTag = "Kida / Bug", isProfessional = false, category = CharacterCategory.INSECTS,
      style = CharacterRigStyle(
        presetId = "bug_ant", bodyForm = RigBodyForm.INSECT, creatureSpecies = CreatureSpecies.ANT,
        skinColorHex = 0xFF991B1B, shirtColorHex = 0xFFB91C1C, pantsColorHex = 0xFF7F1D1D,
        hairColorHex = 0xFF450A0A, accentColorHex = 0xFF450A0A, shoeColorHex = 0xFF450A0A,
        bodyBuild = BodyBuild.SLIM, heightFactor = 0.66f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bug_grasshopper", name = "Tidda (Grasshopper)", roleTag = "Kida / Bug", isProfessional = false, category = CharacterCategory.INSECTS,
      style = CharacterRigStyle(
        presetId = "bug_grasshopper", bodyForm = RigBodyForm.INSECT, creatureSpecies = CreatureSpecies.GRASSHOPPER,
        skinColorHex = 0xFF16A34A, shirtColorHex = 0xFF4ADE80, pantsColorHex = 0xFF15803D,
        hairColorHex = 0xFF14532D, accentColorHex = 0xFFFACC15, shoeColorHex = 0xFF166534,
        bodyBuild = BodyBuild.SLIM, heightFactor = 0.72f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bug_ladybug", name = "Ladybug (Bhring)", roleTag = "Kida / Bug", isProfessional = false, category = CharacterCategory.INSECTS,
      style = CharacterRigStyle(
        presetId = "bug_ladybug", bodyForm = RigBodyForm.INSECT, creatureSpecies = CreatureSpecies.LADYBUG,
        skinColorHex = 0xFFDC2626, shirtColorHex = 0xFFEF4444, pantsColorHex = 0xFF991B1B,
        hairColorHex = 0xFF0F172A, accentColorHex = 0xFF0F172A, shoeColorHex = 0xFF0F172A,
        bodyBuild = BodyBuild.HEAVY, heightFactor = 0.68f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bug_spider", name = "Makdi (Spider)", roleTag = "Kida / Bug", isProfessional = false, category = CharacterCategory.INSECTS,
      style = CharacterRigStyle(
        presetId = "bug_spider", bodyForm = RigBodyForm.INSECT, creatureSpecies = CreatureSpecies.SPIDER,
        skinColorHex = 0xFF312E81, shirtColorHex = 0xFF4338CA, pantsColorHex = 0xFF1E1B4B,
        hairColorHex = 0xFF0F172A, accentColorHex = 0xFFEF4444, shoeColorHex = 0xFF1E1B4B,
        heightFactor = 0.70f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bug_dragonfly", name = "Patanga (Dragonfly)", roleTag = "Kida / Bug", isProfessional = false, category = CharacterCategory.INSECTS,
      style = CharacterRigStyle(
        presetId = "bug_dragonfly", bodyForm = RigBodyForm.INSECT, creatureSpecies = CreatureSpecies.DRAGONFLY,
        skinColorHex = 0xFF0EA5E9, shirtColorHex = 0xFFE0F2FE, pantsColorHex = 0xFF7DD3FC,
        hairColorHex = 0xFF0369A1, accentColorHex = 0xFF10B981, shoeColorHex = 0xFF0F172A,
        bodyBuild = BodyBuild.SLIM, heightFactor = 0.72f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bug_mosquito", name = "Machhar (Mosquito)", roleTag = "Kida / Bug", isProfessional = false, category = CharacterCategory.INSECTS,
      style = CharacterRigStyle(
        presetId = "bug_mosquito", bodyForm = RigBodyForm.INSECT, creatureSpecies = CreatureSpecies.MOSQUITO,
        skinColorHex = 0xFF475569, shirtColorHex = 0xFFCBD5E1, pantsColorHex = 0xFF94A3B8,
        hairColorHex = 0xFF0F172A, accentColorHex = 0xFFDC2626, shoeColorHex = 0xFF1E293B,
        bodyBuild = BodyBuild.SLIM, heightFactor = 0.68f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bug_caterpillar", name = "Illi (Caterpillar)", roleTag = "Kida / Bug", isProfessional = false, category = CharacterCategory.INSECTS,
      style = CharacterRigStyle(
        presetId = "bug_caterpillar", bodyForm = RigBodyForm.INSECT, creatureSpecies = CreatureSpecies.CATERPILLAR,
        skinColorHex = 0xFF84CC16, shirtColorHex = 0xFFD9F99D, pantsColorHex = 0xFF65A30D,
        hairColorHex = 0xFF3F6212, accentColorHex = 0xFF22C55E, shoeColorHex = 0xFF3F6212,
        heightFactor = 0.66f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bug_scorpion", name = "Bichhu (Scorpion)", roleTag = "Kida / Bug", isProfessional = false, category = CharacterCategory.INSECTS,
      style = CharacterRigStyle(
        presetId = "bug_scorpion", bodyForm = RigBodyForm.INSECT, creatureSpecies = CreatureSpecies.SCORPION,
        skinColorHex = 0xFF92400E, shirtColorHex = 0xFFB45309, pantsColorHex = 0xFF78350F,
        hairColorHex = 0xFF451A03, accentColorHex = 0xFFDC2626, shoeColorHex = 0xFF451A03,
        bodyBuild = BodyBuild.MUSCULAR, heightFactor = 0.74f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bug_firefly", name = "Jugnu (Firefly)", roleTag = "Kida / Bug", isProfessional = false, category = CharacterCategory.INSECTS,
      style = CharacterRigStyle(
        presetId = "bug_firefly", bodyForm = RigBodyForm.INSECT, creatureSpecies = CreatureSpecies.FIREFLY,
        skinColorHex = 0xFF334155, shirtColorHex = 0xFFFEF08A, pantsColorHex = 0xFF1E293B,
        hairColorHex = 0xFF0F172A, accentColorHex = 0xFFA3E635, shoeColorHex = 0xFF1E293B,
        heightFactor = 0.68f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bug_cricket", name = "Jhingur (Cricket)", roleTag = "Kida / Bug", isProfessional = false, category = CharacterCategory.INSECTS,
      style = CharacterRigStyle(
        presetId = "bug_cricket", bodyForm = RigBodyForm.INSECT, creatureSpecies = CreatureSpecies.CRICKET,
        skinColorHex = 0xFF78350F, shirtColorHex = 0xFFB45309, pantsColorHex = 0xFF451A03,
        hairColorHex = 0xFF292524, accentColorHex = 0xFFD97706, shoeColorHex = 0xFF451A03,
        bodyBuild = BodyBuild.SLIM, heightFactor = 0.70f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bug_beetle", name = "Gubraila (Beetle)", roleTag = "Kida / Bug", isProfessional = false, category = CharacterCategory.INSECTS,
      style = CharacterRigStyle(
        presetId = "bug_beetle", bodyForm = RigBodyForm.INSECT, creatureSpecies = CreatureSpecies.BEETLE,
        skinColorHex = 0xFF065F46, shirtColorHex = 0xFF10B981, pantsColorHex = 0xFF064E3B,
        hairColorHex = 0xFF0F172A, accentColorHex = 0xFFFACC15, shoeColorHex = 0xFF0F172A,
        bodyBuild = BodyBuild.HEAVY, heightFactor = 0.70f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bug_cockroach", name = "Tilchatta (Cockroach)", roleTag = "Kida / Bug", isProfessional = false, category = CharacterCategory.INSECTS,
      style = CharacterRigStyle(
        presetId = "bug_cockroach", bodyForm = RigBodyForm.INSECT, creatureSpecies = CreatureSpecies.COCKROACH,
        skinColorHex = 0xFF78350F, shirtColorHex = 0xFF92400E, pantsColorHex = 0xFF451A03,
        hairColorHex = 0xFF292524, accentColorHex = 0xFFB45309, shoeColorHex = 0xFF451A03,
        heightFactor = 0.70f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bug_moth", name = "Night Moth (Patanga)", roleTag = "Kida / Bug", isProfessional = false, category = CharacterCategory.INSECTS,
      style = CharacterRigStyle(
        presetId = "bug_moth", bodyForm = RigBodyForm.INSECT, creatureSpecies = CreatureSpecies.MOTH,
        skinColorHex = 0xFF57534E, shirtColorHex = 0xFFFEF3C7, pantsColorHex = 0xFFD6D3D1,
        hairColorHex = 0xFF292524, accentColorHex = 0xFFF59E0B, shoeColorHex = 0xFF44403C,
        heightFactor = 0.72f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bug_wasp", name = "Tataiya (Wasp)", roleTag = "Kida / Bug", isProfessional = false, category = CharacterCategory.INSECTS,
      style = CharacterRigStyle(
        presetId = "bug_wasp", bodyForm = RigBodyForm.INSECT, creatureSpecies = CreatureSpecies.WASP,
        skinColorHex = 0xFFFACC15, shirtColorHex = 0xFFE0F2FE, pantsColorHex = 0xFF18181B,
        hairColorHex = 0xFF18181B, accentColorHex = 0xFFEA580C, shoeColorHex = 0xFF18181B,
        bodyBuild = BodyBuild.SLIM, heightFactor = 0.70f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bug_centipede", name = "Kankhajura (Centipede)", roleTag = "Kida / Bug", isProfessional = false, category = CharacterCategory.INSECTS,
      style = CharacterRigStyle(
        presetId = "bug_centipede", bodyForm = RigBodyForm.INSECT, creatureSpecies = CreatureSpecies.CENTIPEDE,
        skinColorHex = 0xFFDC2626, shirtColorHex = 0xFFF97316, pantsColorHex = 0xFF7F1D1D,
        hairColorHex = 0xFF1C1917, accentColorHex = 0xFFFACC15, shoeColorHex = 0xFF450A0A,
        bodyBuild = BodyBuild.SLIM, heightFactor = 0.68f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bug_snail", name = "Ghongha (Snail)", roleTag = "Kida / Bug", isProfessional = false, category = CharacterCategory.INSECTS,
      style = CharacterRigStyle(
        presetId = "bug_snail", bodyForm = RigBodyForm.INSECT, creatureSpecies = CreatureSpecies.SNAIL,
        skinColorHex = 0xFFFEF08A, shirtColorHex = 0xFFB45309, pantsColorHex = 0xFFD97706,
        hairColorHex = 0xFF78350F, accentColorHex = 0xFFF59E0B, shoeColorHex = 0xFF78350F,
        bodyBuild = BodyBuild.HEAVY, heightFactor = 0.68f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bug_mantis", name = "Praying Mantis", roleTag = "Kida / Bug", isProfessional = false, category = CharacterCategory.INSECTS,
      style = CharacterRigStyle(
        presetId = "bug_mantis", bodyForm = RigBodyForm.INSECT, creatureSpecies = CreatureSpecies.MANTIS,
        skinColorHex = 0xFF22C55E, shirtColorHex = 0xFF86EFAC, pantsColorHex = 0xFF16A34A,
        hairColorHex = 0xFF14532D, accentColorHex = 0xFFFACC15, shoeColorHex = 0xFF166534,
        bodyBuild = BodyBuild.SLIM, heightFactor = 0.74f,
      ),
    ),
    BuiltInCharacterPreset(
      id = "bug_silkworm", name = "Resham Keet (Silkworm)", roleTag = "Kida / Bug", isProfessional = false, category = CharacterCategory.INSECTS,
      style = CharacterRigStyle(
        presetId = "bug_silkworm", bodyForm = RigBodyForm.INSECT, creatureSpecies = CreatureSpecies.SILKWORM,
        skinColorHex = 0xFFFFFBEB, shirtColorHex = 0xFFFEF3C7, pantsColorHex = 0xFFFDE68A,
        hairColorHex = 0xFF92400E, accentColorHex = 0xFFFB7185, shoeColorHex = 0xFFD97706,
        heightFactor = 0.66f,
      ),
    ),
  )
}
