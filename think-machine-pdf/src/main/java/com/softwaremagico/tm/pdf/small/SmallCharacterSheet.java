package com.softwaremagico.tm.pdf.small;

/*-
 * #%L
 * Think Machine 4E (PDF Sheets)
 * %%
 * Copyright (C) 2017 - 2026 Softwaremagico
 * %%
 * This program is free software; you can redistribute it and/or modify it under
 * the terms of the GNU General Public License as published by the Free Software
 * Foundation; either version 2 of the License, or (at your option) any later version.
 * #L%
 */

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.softwaremagico.tm.character.CharacterPlayer;
import com.softwaremagico.tm.character.characteristics.CharacteristicName;
import com.softwaremagico.tm.character.equipment.weapons.Weapon;
import com.softwaremagico.tm.character.equipment.weapons.WeaponDamage;
import com.softwaremagico.tm.character.occultism.OccultismPathFactory;
import com.softwaremagico.tm.character.occultism.OccultismTypeFactory;
import com.softwaremagico.tm.character.resistances.Resistance;
import com.softwaremagico.tm.character.resistances.ResistanceType;
import com.softwaremagico.tm.character.skills.Skill;
import com.softwaremagico.tm.character.skills.SkillFactory;
import com.softwaremagico.tm.exceptions.InvalidXmlElementException;
import com.softwaremagico.tm.exceptions.MaxValueExceededException;
import com.softwaremagico.tm.pdf.complete.PdfDocument;
import com.softwaremagico.tm.pdf.complete.FadingSunsTheme;
import com.softwaremagico.tm.txt.TextFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Compact 4E character sheet, designed for A5 and the two-up party sheet.
 */
public class SmallCharacterSheet extends PdfDocument {
    private static final Font LINE = new Font(FadingSunsTheme.getLineFont(), 7);
    private static final Font HANDWRITING = new Font(FadingSunsTheme.getHandwrittingFont(),
            FadingSunsTheme.getHandWrittingFontSize(7));
    private static final Font TITLE = new Font(FadingSunsTheme.getTitleFont(), 10);
    private static final int TABLE_WIDTH_PERCENT = 100;
    private static final int CHARACTERISTIC_GROUP_SIZE = 3;
    private static final int PAIR_SIZE = 2;
    private static final int EMPTY_TRAIT_ROWS = 8;
    private static final int WEAPON_ROWS = 9;
    private static final int IDENTITY_HEIGHT = 40;
    private static final int CHARACTERISTICS_HEIGHT = 68;
    private static final int TRAITS_HEIGHT = 185;
    private static final int SKILLS_HEIGHT = 270;
    private static final int UPPER_HEIGHT = 320;
    private static final int COMBAT_HEIGHT = 105;
    private final CharacterPlayer character;

    public SmallCharacterSheet(CharacterPlayer character) {
        this.character = character;
    }

    @Override
    protected Rectangle getPageSize() {
        return PageSize.A5;
    }

    @Override
    protected void createContent(Document document) throws InvalidXmlElementException, DocumentException {
        createCharacterPDF(document, character);
    }

    @Override
    protected void addEvent(PdfWriter writer) {
        super.addEvent(writer);
        writer.setPageEvent(new SmallSheetBackgroundEvent());
    }

    private static String label(String id) {
        return TextFactory.getInstance().getElement(id).getNameRepresentation();
    }

    private static PdfPTable table(int columns) {
        final PdfPTable table = new PdfPTable(columns);
        table.setWidthPercentage(TABLE_WIDTH_PERCENT);
        table.getDefaultCell().setBorder(Rectangle.NO_BORDER);
        table.getDefaultCell().setPadding(0);
        return table;
    }

    private static void section(PdfPTable table, String title, int columns) {
        final PdfPCell cell = new PdfPCell(new Phrase(title, TITLE));
        cell.setColspan(columns);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(2);
        cell.setBorder(Rectangle.NO_BORDER);
        table.addCell(cell);
    }

    private static void text(PdfPTable table, String value, int columns) {
        final PdfPCell cell = new PdfPCell(new Phrase(value == null ? "" : value, LINE));
        cell.setColspan(columns);
        cell.setPadding(1);
        cell.setBorder(Rectangle.NO_BORDER);
        table.addCell(cell);
    }

    private static void addParagraph(PdfPTable table, Paragraph paragraph, int columns) {
        final PdfPCell cell = new PdfPCell(paragraph);
        cell.setColspan(columns);
        cell.setPadding(1);
        cell.setBorder(Rectangle.NO_BORDER);
        table.addCell(cell);
    }

    private static void field(PdfPTable table, String label, Object value, int columns) {
        final Paragraph paragraph = new Paragraph();
        paragraph.add(new Chunk(label + ": ", LINE));
        paragraph.add(new Chunk(value == null ? "___" : value.toString(), HANDWRITING));
        addParagraph(table, paragraph, columns);
    }

    private static void fields(PdfPTable table, Object... pairs) {
        final Paragraph paragraph = new Paragraph();
        for (int i = 0; i < pairs.length; i += PAIR_SIZE) {
            if (i > 0) {
                paragraph.add(new Chunk("  ", LINE));
            }
            paragraph.add(new Chunk(pairs[i] + ": ", LINE));
            paragraph.add(new Chunk(pairs[i + 1] == null ? "___" : pairs[i + 1].toString(), HANDWRITING));
        }
        addParagraph(table, paragraph, 1);
    }

    private static void traitRows(PdfPTable table, List<String> entries) {
        for (int i = 0; i < Math.max(EMPTY_TRAIT_ROWS, entries.size()); i++) {
            text(table, i < entries.size() ? entries.get(i) : "____________________", 1);
        }
    }

    private static Integer skillRank(CharacterPlayer player, Skill skill) {
        if (player == null) {
            return null;
        }
        try {
            int untrainedValue = skill.isNatural() ? Skill.NATURAL_SKILL_INITIAL_VALUE : 0;
            if (player.getSpecie() != null) {
                untrainedValue += player.getSpecie().getSkillBonus(skill.getId());
            }
            final int value = player.getSkillValue(skill);
            return value > untrainedValue ? value : null;
        } catch (MaxValueExceededException e) {
            return e.getMaxValue();
        }
    }

    private static void skill(PdfPTable table, Skill skill, CharacterPlayer player) {
        final StringBuilder name = new StringBuilder(skill.getNameRepresentation());
        if (skill.isNatural()) {
            name.append(" (").append(Skill.NATURAL_SKILL_INITIAL_VALUE).append(")");
        }
        text(table, name.toString(), 1);
        final Integer rank = skillRank(player, skill);
        if (rank == null) {
            text(table, "____", 1);
        } else {
            final Paragraph paragraph = new Paragraph();
            paragraph.add(new Chunk(rank.toString(), HANDWRITING));
            addParagraph(table, paragraph, 1);
        }
    }

    private static void bordered(PdfPTable target, PdfPTable content, float height) {
        final PdfPCell cell = new PdfPCell(content);
        cell.setPadding(1);
        cell.setBorderWidth(1);
        cell.setMinimumHeight(height);
        target.addCell(cell);
    }

    protected PdfPTable createCharacterContent(CharacterPlayer player) throws InvalidXmlElementException {
        final PdfPTable result = table(1);
        final PdfPTable upper = new PdfPTable(new float[]{2.2f, 1f});
        upper.setWidthPercentage(TABLE_WIDTH_PERCENT);
        final PdfPTable left = table(1);
        final PdfPTable identity = table(2);
        field(identity, label("name"), player == null ? null : player.getCompleteNameRepresentation(), 1);
        field(identity, label("specie"), player == null || player.getSpecie() == null ? null
                : player.getSpecie().getNameRepresentation(), 1);
        field(identity, label("level"), player == null ? null : player.getLevel(), 1);
        field(identity, label("upbringing"), player == null || player.getUpbringing() == null ? null
                : player.getUpbringing().getNameRepresentation(), 1);
        field(identity, label("faction"), player == null || player.getFaction() == null ? null
                : player.getFaction().getNameRepresentation(), 1);
        field(identity, label("calling"), player == null || player.getCalling() == null ? null
                : player.getCallingCombinationRepresentation(" / "), 2);
        bordered(left, identity, IDENTITY_HEIGHT);

        final PdfPTable characteristics = table(CHARACTERISTIC_GROUP_SIZE);
        section(characteristics, label("characteristics"), CHARACTERISTIC_GROUP_SIZE);
        for (final String group : List.of("bodyCharacteristics", "mindCharacteristics", "spiritCharacteristics")) {
            section(characteristics, label(group), 1);
        }
        final CharacteristicName[] names = CharacteristicName.getBasicCharacteristics();
        for (int row = 0; row < CHARACTERISTIC_GROUP_SIZE; row++) {
            for (int group = 0; group < CHARACTERISTIC_GROUP_SIZE; group++) {
                final CharacteristicName characteristic = names[group * CHARACTERISTIC_GROUP_SIZE + row];
                field(characteristics, label(characteristic.getId()),
                        player == null ? null : player.getCharacteristicValue(characteristic), 1);
            }
        }
        bordered(left, characteristics, CHARACTERISTICS_HEIGHT);

        final PdfPTable skills = new PdfPTable(new float[]{4f, 1f});
        skills.setWidthPercentage(TABLE_WIDTH_PERCENT);
        section(skills, label("skills"), 2);
        final List<Skill> sortedSkills = SkillFactory.getInstance().getElements().stream()
                .sorted(Comparator.comparing(skill -> skill.getName().getTranslatedText())).collect(Collectors.toList());
        for (final Skill skill : sortedSkills) {
            skill(skills, skill, player);
        }
        final PdfPTable traits = table(2);
        final PdfPTable capabilities = table(1);
        section(capabilities, label("capabilities"), 1);
        traitRows(capabilities, player == null ? List.of() : player.getCapabilitiesWithSpecialization().stream()
                .map(capability -> capability.getNameRepresentation()).sorted().toList());
        bordered(traits, capabilities, TRAITS_HEIGHT);
        final PdfPTable perks = table(1);
        section(perks, label("perks"), 1);
        final List<String> benefits = new ArrayList<>();
        if (player != null && player.getFaction() != null && player.getFaction().get() != null
                && (player.getFaction().get().getBlessing() != null || player.getFaction().get().getCurse() != null)) {
            final String blessing = player.getFaction().get().getBlessing() == null ? ""
                    : player.getFaction().get().getBlessing().getNameRepresentation();
            final String curse = player.getFaction().get().getCurse() == null ? ""
                    : player.getFaction().get().getCurse().getNameRepresentation();
            benefits.add(blessing + (!blessing.isEmpty() && !curse.isEmpty() ? " / " : "") + curse);
        }
        if (player != null) {
            benefits.addAll(player.getPerks().stream().map(perk -> perk.getNameRepresentation()).sorted().toList());
        }
        traitRows(perks, benefits);
        bordered(traits, perks, TRAITS_HEIGHT);
        left.addCell(traits);

        upper.addCell(left);
        final PdfPTable right = table(1);
        bordered(right, skills, SKILLS_HEIGHT);
        section(right, label("armor"), 1);
        if (player == null || player.getBestArmor() == null) {
            text(right, "____________________", 1);
        } else {
            text(right, player.getBestArmor().getNameRepresentation() + " " + label("armorRating") + " "
                    + Resistance.getBonus(ResistanceType.BODY, player.getBestArmor()), 1);
        }
        if (player != null && player.getBestShield() != null) {
            text(right, player.getBestShield().getNameRepresentation() + " "
                    + player.getBestShield().getImpact() + "/" + player.getBestShield().getForce()
                    + " (" + player.getBestShield().getHits() + " " + label("shieldHits") + ")", 1);
        }
        upper.addCell(right);
        result.getDefaultCell().setMinimumHeight(UPPER_HEIGHT);
        result.addCell(upper);
        result.getDefaultCell().setMinimumHeight(COMBAT_HEIGHT);
        result.addCell(createCombatContent(player));
        result.getDefaultCell().setMinimumHeight(0);
        fields(result, label("resistance"), player == null ? null : player.getBodyResistance() + " / "
                + player.getMindResistance() + " / " + player.getSpiritResistance());
        fields(result, label("vitality"), player == null ? null : player.getVitalityValue(),
                label("bank"), player == null ? null : player.getBank(),
                label("surges"), player == null ? null : player.getSurgesRating() + "/" + player.getSurgesNumber(),
                label("revivals"), player == null ? null
                        : player.getRevivalsRating() + "/" + player.getRevivalsNumber());
        return result;
    }

    private PdfPTable createCombatContent(CharacterPlayer player) {
        final PdfPTable lower = new PdfPTable(new float[]{1f, 1.6f});
        final PdfPTable weapons = table(1);
        section(weapons, label("combat"), 1);
        if (player != null) {
            for (final Weapon weapon : player.getWeapons()) {
                final StringBuilder description = new StringBuilder(weapon.getNameRepresentation());
                if (weapon.getWeaponDamages() != null) {
                    for (final WeaponDamage damage : weapon.getWeaponDamages()) {
                        if (damage != null) {
                            description.append("  ").append(label("weaponDamage")).append(" ").append(damage.getDamage());
                            if (damage.getRange() != null && !damage.getRange().isBlank()) {
                                description.append(" / ").append(damage.getRange());
                            }
                            if (damage.getRate() != null && !damage.getRate().isBlank()) {
                                description.append(" / ").append(label("weaponRate")).append(" ").append(damage.getRate());
                            }
                        }
                    }
                }
                text(weapons, description.toString(), 1);
            }
        }
        final int weaponCount = player == null ? 0 : player.getWeapons().size();
        for (int i = weaponCount; i < WEAPON_ROWS; i++) {
            text(weapons, "________________________________________", 1);
        }
        final PdfPTable special = table(1);
        if (player != null && !player.getCyberdevices().isEmpty()) {
            section(special, label("cyberdevices"), 1);
            text(special, player.getCyberdevices().stream().map(device -> device.getNameRepresentation())
                    .sorted().collect(Collectors.joining(", ")), 1);
        }
        if (player == null || (player.getOccultismLevel(OccultismTypeFactory.getPsi()) > 0
                || player.getOccultismLevel(OccultismTypeFactory.getTheurgy()) > 0
                || !player.getSelectedPowers().isEmpty())) {
            section(special, label("occultism"), 1);
            if (player == null) {
                field(special, label("psi"), null, 1);
                field(special, label("theurgy"), null, 1);
                text(special, "____________________", 1);
            } else {
                if (player.getOccultismLevel(OccultismTypeFactory.getPsi()) > 0) {
                    fields(special, label("psi"), player.getOccultismLevel(OccultismTypeFactory.getPsi()),
                            label("urge"), player.getDarkSideLevel(OccultismTypeFactory.getPsi()));
                }
                if (player.getOccultismLevel(OccultismTypeFactory.getTheurgy()) > 0) {
                    fields(special, label("theurgy"), player.getOccultismLevel(OccultismTypeFactory.getTheurgy()),
                            label("hubris"), player.getDarkSideLevel(OccultismTypeFactory.getTheurgy()));
                }
                for (final String pathId : player.getSelectedPowers().keySet().stream().sorted().toList()) {
                    final String powers = player.getSelectedPowers().get(pathId).stream()
                            .sorted(Comparator.comparing(power -> power.getNameRepresentation()))
                            .map(power -> power.getNameRepresentation() + " (" + power.getOccultismLevel() + ")")
                            .collect(Collectors.joining(", "));
                    text(special, OccultismPathFactory.getInstance().getElement(pathId).getNameRepresentation()
                            + ": " + powers, 1);
                }
            }
        }
        lower.addCell(special);
        lower.addCell(weapons);
        return lower;
    }

    @Override
    protected void createCharacterPDF(Document document, CharacterPlayer player)
            throws DocumentException, InvalidXmlElementException {
        document.add(createCharacterContent(player));
    }

    @Override
    protected void addDocumentWriterEvents(PdfWriter writer) {
        writer.setPageEvent(new SmallSheetBackgroundEvent());
    }
}
