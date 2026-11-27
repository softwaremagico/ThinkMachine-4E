package com.softwaremagico.tm.export.pdf;

/*-
 * #%L
 * Think Machine 4E (PDF Sheets)
 * %%
 * Copyright (C) 2017 - 2026 Softwaremagico
 * %%
 * This software is designed by Jorge Hortelano Otero. Jorge Hortelano Otero
 * <softwaremagico@gmail.com> Valencia (Spain).
 *
 * This program is free software; you can redistribute it and/or modify it under
 * the terms of the GNU General Public License as published by the Free Software
 * Foundation; either version 2 of the License, or (at your option) any later
 * version.
 *
 * This program is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE. See the GNU General Public License for more
 * details.
 *
 * You should have received a copy of the GNU General Public License along with
 * this program; If not, see <http://www.gnu.org/licenses/gpl-3.0.html>.
 * #L%
 */


import com.softwaremagico.tm.character.CharacterExamples;
import com.softwaremagico.tm.character.CharacterPlayer;
import com.softwaremagico.tm.character.Selection;
import com.softwaremagico.tm.character.cybernetics.CyberdeviceFactory;
import com.softwaremagico.tm.character.occultism.OccultismPathFactory;
import com.softwaremagico.tm.character.occultism.OccultismTypeFactory;
import com.softwaremagico.tm.character.perks.PerkFactory;
import com.softwaremagico.tm.language.Translator;
import com.softwaremagico.tm.pdf.small.SmallCharacterSheet;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import com.lowagie.text.PageSize;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Integration tests for PDF small character sheet generation.
 */
@Test(groups = {"characterPdfGeneration"})
public class SmallCharacterSheetCreationTest extends PdfGeneration {

    /**
     * Creates the output folder used by PDF tests.
     *
     * @throws IOException if the output folder cannot be created.
     */
    @BeforeClass
    public void prepareFolder() throws IOException {
        Files.createDirectories(Paths.get(OUTPUT_FOLDER));
    }

    /**
     * Generates an empty Spanish PDF small character sheet.
     */
    @Test
    public void emptyPdfSpanish() {
        Translator.setLanguage("ES");
        final SmallCharacterSheet sheet = new SmallCharacterSheet(null);
        Assert.assertEquals(sheet.createFile(OUTPUT_FOLDER + "FadingSuns_Small_ES.pdf"), 1);
    }

    /**
     * Generates an empty English PDF small character sheet.
     */
    @Test
    public void emptyPdfEnglish() {
        Translator.setLanguage("EN");
        final SmallCharacterSheet sheet = new SmallCharacterSheet(null);
        Assert.assertEquals(sheet.createFile(OUTPUT_FOLDER + "FadingSuns_Small_EN.pdf"), 1);
    }

    /**
     * Generates a populated Spanish PDF small character sheet.
     */
    @Test
    public void characterPdfSpanish() {
        Translator.setLanguage("ES");
        final SmallCharacterSheet sheet = new SmallCharacterSheet(CharacterExamples.generateHumanNobleDecadosCommander());
        Assert.assertEquals(sheet.createFile(OUTPUT_FOLDER + "CharacterFS_Small_ES.pdf"), 1);
    }

    /**
     * Generates a populated English PDF small character sheet.
     */
    @Test
    public void characterPdfEnglish() {
        Translator.setLanguage("EN");
        final SmallCharacterSheet sheet = new SmallCharacterSheet(CharacterExamples.generateHumanNobleDecadosCommander());
        Assert.assertEquals(sheet.createFile(OUTPUT_FOLDER + "CharacterFS_Small_EN.pdf"), 1);
    }

    /**
     * Generates an English PDF for a level-2 character after changing calling at level up.
     */
    @Test
    public void characterPdfEnglishWithCallingCombinationAtLevel2() {
        Translator.setLanguage("EN");
        final var characterPlayer = CharacterExamples.generateHumanNobleDecadosCommander();
        characterPlayer.addLevel().setCalling("conspiracist");
        CharacterExamples.populateLevel(characterPlayer);

        Assert.assertEquals(characterPlayer.getLevel(), 2);
        Assert.assertEquals(characterPlayer.getCallingCombinationRepresentation(" / "), "Commander / Conspiracist");

        final SmallCharacterSheet sheet = new SmallCharacterSheet(characterPlayer);
        Assert.assertEquals(sheet.createFile(OUTPUT_FOLDER + "CharacterFS_Small_EN_callings_level2.pdf"), 1);
    }

    @Test
    public void compactSheetContainsCharacterData() throws Exception {
        Translator.setLanguage("EN");
        final var player = CharacterExamples.generateHumanNobleDecadosCommander();
        player.addLevel().setCalling("conspiracist");
        CharacterExamples.populateLevel(player);
        final PdfReader reader = new PdfReader(new SmallCharacterSheet(player).generate());
        try {
            Assert.assertEquals(reader.getNumberOfPages(), 1);
            Assert.assertEquals(reader.getPageSize(1).getWidth(), PageSize.A5.getWidth(), 0.1f);
            Assert.assertEquals(reader.getPageSize(1).getHeight(), PageSize.A5.getHeight(), 0.1f);
            final String text = new PdfTextExtractor(reader).getTextFromPage(1);
            Assert.assertTrue(text.contains(player.getCompleteNameRepresentation()));
            Assert.assertTrue(text.contains("Commander / Conspiracist"));
            Assert.assertTrue(text.contains("Characteristics"));
            Assert.assertTrue(text.contains("Skills"));
            Assert.assertTrue(text.contains("Vitality"));
            Assert.assertTrue(text.contains("Dueling e-Shield"));
            Assert.assertTrue(text.contains(player.getWeapons().get(0).getNameRepresentation()));
        } finally {
            reader.close();
        }
    }

    @Test
    public void emptyCompactSheetContainsTranslatedFields() throws Exception {
        Translator.setLanguage("ES");
        final PdfReader reader = new PdfReader(new SmallCharacterSheet(null).generate());
        try {
            Assert.assertEquals(reader.getNumberOfPages(), 1);
            final String text = new PdfTextExtractor(reader).getTextFromPage(1);
            Assert.assertTrue(text.contains("Características"));
            Assert.assertTrue(text.contains("Vitalidad"));
        } finally {
            reader.close();
        }
    }

    @Test
    public void compactSheetShowsSelectedOccultismAndCyberdevices() throws Exception {
        Translator.setLanguage("EN");
        final CharacterPlayer player = new CharacterPlayer();
        player.setSpecie("obun");
        player.setUpbringing("merchant");
        player.setFaction("societyOfStPaulus");
        player.setCalling("psychic");
        CharacterExamples.populateCharacter(player);
        player.getCalling().getSelectedPerksOptions().get(0).getSelections()
                .add(new Selection(PerkFactory.getInstance().getElement(PerkFactory.PSYCHIC_POWERS_PERK)));
        player.getCalling().getSelectedPerksOptions().get(0).getSelections()
                .add(new Selection(CyberdeviceFactory.getInstance().getElement("pandoranDataInterface")));
        final var path = OccultismPathFactory.getInstance().getElement("farHand");
        final var power = path.getOccultismPowers().get("liftingHand");
        player.addOccultismPower(power);
        player.setDarkSideLevel(OccultismTypeFactory.getPsi(), 2);
        final PdfReader reader = new PdfReader(new SmallCharacterSheet(player).generate());
        try {
            final StringBuilder text = new StringBuilder();
            for (int page = 1; page <= reader.getNumberOfPages(); page++) {
                text.append(new PdfTextExtractor(reader).getTextFromPage(page));
            }
            Assert.assertTrue(text.toString().contains(path.getNameRepresentation()));
            Assert.assertTrue(text.toString().contains(power.getNameRepresentation()));
            Assert.assertTrue(text.toString().contains("Urge"));
            Assert.assertTrue(text.toString().contains(CyberdeviceFactory.getInstance()
                    .getElement("pandoranDataInterface").getNameRepresentation()));
        } finally {
            reader.close();
        }
    }

    @Test
    public void compactSheetDoesNotPrintUntrainedSkillRanks() throws Exception {
        Translator.setLanguage("ES");
        final PdfReader reader = new PdfReader(new SmallCharacterSheet(null).generate());
        try {
            final String text = new PdfTextExtractor(reader).getTextFromPage(1);
            Assert.assertTrue(text.contains("Academia (3)"));
            Assert.assertFalse(text.contains("Academia 0"));
            Assert.assertFalse(text.contains("Alquimia 0"));
        } finally {
            reader.close();
        }
    }

    @Test
    public void compactSheetMovesBlessingsIntoBenefits() throws Exception {
        Translator.setLanguage("ES");
        final var player = CharacterExamples.generateHumanNobleDecadosCommander();
        final String blessing = player.getFaction().get().getBlessing().getNameRepresentation();
        final PdfReader reader = new PdfReader(new SmallCharacterSheet(player).generate());
        try {
            final String text = new PdfTextExtractor(reader).getTextFromPage(1);
            Assert.assertTrue(text.contains("Beneficios"));
            Assert.assertTrue(text.contains(blessing));
            Assert.assertFalse(text.contains("Bendiciones"));
        } finally {
            reader.close();
        }
    }

    @Test
    public void compactSheetShowsResistanceOnlyOnce() throws Exception {
        Translator.setLanguage("ES");
        final var player = CharacterExamples.generateHumanNobleDecadosCommander();
        final PdfReader reader = new PdfReader(new SmallCharacterSheet(player).generate());
        try {
            final String text = new PdfTextExtractor(reader).getTextFromPage(1);
            final String resistance = "Resistencia:";
            int occurrences = 0;
            int index = text.indexOf(resistance);
            while (index >= 0) {
                occurrences++;
                index = text.indexOf(resistance, index + resistance.length());
            }
            Assert.assertEquals(occurrences, 1);
        } finally {
            reader.close();
        }
    }

    @Test
    public void compactSectionsKeepTheirHeightForEmptyAndPopulatedCharacters() throws Exception {
        Translator.setLanguage("EN");
        final PdfPTable blank = new InspectableSmallSheet(null).content();
        final PdfPTable populated = new InspectableSmallSheet(
                CharacterExamples.generateHumanNobleDecadosCommander()).content();
        blank.setTotalWidth(360);
        populated.setTotalWidth(360);
        Assert.assertEquals(blank.getRowHeight(0), populated.getRowHeight(0), 0.1f);
        Assert.assertEquals(blank.getRowHeight(1), populated.getRowHeight(1), 0.1f);
    }

    private static class InspectableSmallSheet extends SmallCharacterSheet {
        private final CharacterPlayer player;

        InspectableSmallSheet(CharacterPlayer player) {
            super(player);
            this.player = player;
        }

        PdfPTable content() {
            return createCharacterContent(player);
        }
    }
}
