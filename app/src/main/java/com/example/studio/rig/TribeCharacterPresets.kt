package com.example.studio.rig

import com.example.studio.model.BodyBuild
import com.example.studio.model.CharacterArtStyle
import com.example.studio.model.CharacterCategory
import com.example.studio.model.CharacterOutfit
import com.example.studio.model.CharacterRigStyle
import com.example.studio.model.FaceStyle
import com.example.studio.model.HairStyle
import com.example.studio.model.HandHeldProp

/**
 * Primitive stick-limb tribe characters inspired by the user's attached coastal illustration:
 * pale cream round heads, expressive black dot eyes & smiles, solid black stick limbs,
 * tattered one-shoulder brown fur pelt tunics, and EMPTY hands (no fish, crab, or props).
 */
object TribeCharacterPresets {
  val presets: List<BuiltInCharacterPreset> = listOf(
    BuiltInCharacterPreset(
      id = "tribe_spiky",
      name = "Tribe Spiky",
      roleTag = "Wild Spiky",
      isProfessional = false,
      category = CharacterCategory.PRIMITIVE_TRIBE,
      style = CharacterRigStyle(
        presetId = "tribe_spiky",
        artStyle = CharacterArtStyle.TRIBE_STICK,
        faceStyle = FaceStyle.STICKMAN_SIMPLE,
        bodyBuild = BodyBuild.STANDARD,
        heightFactor = 1.04f,
        widthFactor = 1.0f,
        skinColorHex = 0xFFFAF0E2,
        shirtColorHex = 0xFF9A6D43,
        pantsColorHex = 0xFF151518,
        hairColorHex = 0xFF16171B,
        accentColorHex = 0xFF4E3118,
        shoeColorHex = 0xFF151518,
        hairStyle = HairStyle.TRIBE_SPIKY_BLACK,
        outfit = CharacterOutfit.TRIBE_FUR_PELT,
        handProp = HandHeldProp.NONE,
        hasWalkingStick = false,
        hasCheekBlush = false,
      ),
    ),
    BuiltInCharacterPreset(
      id = "tribe_grey",
      name = "Tribe Grey",
      roleTag = "Elder Grey",
      isProfessional = false,
      category = CharacterCategory.PRIMITIVE_TRIBE,
      style = CharacterRigStyle(
        presetId = "tribe_grey",
        artStyle = CharacterArtStyle.TRIBE_STICK,
        faceStyle = FaceStyle.STICKMAN_SIMPLE,
        bodyBuild = BodyBuild.STANDARD,
        heightFactor = 1.00f,
        widthFactor = 1.0f,
        skinColorHex = 0xFFFAF0E2,
        shirtColorHex = 0xFF9A6D43,
        pantsColorHex = 0xFF151518,
        hairColorHex = 0xFF9B9EA2,
        accentColorHex = 0xFF4E3118,
        shoeColorHex = 0xFF151518,
        hairStyle = HairStyle.TRIBE_MESSY_GREY,
        outfit = CharacterOutfit.TRIBE_FUR_PELT,
        handProp = HandHeldProp.NONE,
        hasWalkingStick = false,
        hasCheekBlush = false,
      ),
    ),
    BuiltInCharacterPreset(
      id = "tribe_shaggy",
      name = "Tribe Shaggy",
      roleTag = "Shaggy Hair",
      isProfessional = false,
      category = CharacterCategory.PRIMITIVE_TRIBE,
      style = CharacterRigStyle(
        presetId = "tribe_shaggy",
        artStyle = CharacterArtStyle.TRIBE_STICK,
        faceStyle = FaceStyle.STICKMAN_SIMPLE,
        bodyBuild = BodyBuild.STANDARD,
        heightFactor = 0.99f,
        widthFactor = 1.0f,
        skinColorHex = 0xFFFAF0E2,
        shirtColorHex = 0xFF8F623A,
        pantsColorHex = 0xFF151518,
        hairColorHex = 0xFF16171B,
        accentColorHex = 0xFF492C15,
        shoeColorHex = 0xFF151518,
        hairStyle = HairStyle.TRIBE_SHAGGY_FULL,
        outfit = CharacterOutfit.TRIBE_FUR_PELT,
        handProp = HandHeldProp.NONE,
        hasWalkingStick = false,
        hasCheekBlush = false,
      ),
    ),
    BuiltInCharacterPreset(
      id = "tribe_kid",
      name = "Tribe Kid",
      roleTag = "Little Kid",
      isProfessional = false,
      category = CharacterCategory.PRIMITIVE_TRIBE,
      style = CharacterRigStyle(
        presetId = "tribe_kid",
        artStyle = CharacterArtStyle.TRIBE_STICK,
        faceStyle = FaceStyle.STICKMAN_SIMPLE,
        bodyBuild = BodyBuild.KID,
        heightFactor = 0.68f,
        widthFactor = 1.0f,
        skinColorHex = 0xFFFAF0E2,
        shirtColorHex = 0xFF9A6D43,
        pantsColorHex = 0xFF151518,
        hairColorHex = 0xFF16171B,
        accentColorHex = 0xFF4E3118,
        shoeColorHex = 0xFF151518,
        hairStyle = HairStyle.TRIBE_KID_TUFTS,
        outfit = CharacterOutfit.TRIBE_FUR_PELT,
        handProp = HandHeldProp.NONE,
        hasWalkingStick = false,
        hasCheekBlush = false,
      ),
    ),
  )
}
