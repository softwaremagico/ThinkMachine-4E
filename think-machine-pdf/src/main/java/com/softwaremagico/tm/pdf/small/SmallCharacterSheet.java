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

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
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
import com.softwaremagico.tm.pdf.complete.events.SheetBackgroundEvent;
import com.softwaremagico.tm.txt.TextFactory;

import java.awt.Color;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Compact 4E character sheet, designed for A5 and the two-up party sheet.
 */
public class SmallCharacterSheet extends PdfDocument {
    private static final Font TEXT = new Font(Font.HELVETICA, 7);
    private static final Font TITLE = new Font(Font.HELVETICA, 7, Font.BOLD, Color.WHITE);
    private static final Color TITLE_BACKGROUND = new Color(75, 65, 57);
    private static final int TABLE_WIDTH_PERCENT = 100;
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
        writer.setPageEvent(new SheetBackgroundEvent());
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
        cell.setBackgroundColor(TITLE_BACKGROUND);
        cell.setColspan(columns);
        cell.setPadding(2);
        cell.setBorder(Rectangle.NO_BORDER);
        table.addCell(cell);
    }

    private static void text(PdfPTable table, String value, int columns) {
        final PdfPCell cell = new PdfPCell(new Phrase(value == null ? "" : value, TEXT));
        cell.setColspan(columns);
        cell.setPadding(2);
        cell.setBorder(Rectangle.NO_BORDER);
        table.addCell(cell);
    }

    private static String value(String label, Object value) {
        return label + ": " + (value == null ? "________________" : value);
    }

    protected PdfPTable createCharacterContent(CharacterPlayer player) throws InvalidXmlElementException {
        final PdfPTable result = table(1);
        section(result, label("name"), 1);
        text(result, player == null ? "________________________________________"
                : player.getCompleteNameRepresentation(), 1);
        final PdfPTable identity = table(2);
        text(identity, value(label("specie"), player == null || player.getSpecie() == null ? null
                : player.getSpecie().getNameRepresentation()), 1);
        text(identity, value(label("level"), player == null ? null : player.getLevel()), 1);
        text(identity, value(label("upbringing"), player == null || player.getUpbringing() == null ? null
                : player.getUpbringing().getNameRepresentation()), 1);
        text(identity, value(label("faction"), player == null || player.getFaction() == null ? null
                : player.getFaction().getNameRepresentation()), 1);
        text(identity, value(label("calling"), player == null || player.getCalling() == null ? null
                : player.getCallingCombinationRepresentation(" / ")), 2);
        result.addCell(identity);

        final PdfPTable basics = table(2);
        final PdfPTable characteristics = table(2);
        section(characteristics, label("characteristics"), 2);
        for (final CharacteristicName characteristic : CharacteristicName.getBasicCharacteristics()) {
            text(characteristics, label(characteristic.getId()), 1);
            text(characteristics, player == null ? "___" : String.valueOf(player.getCharacteristicValue(characteristic)), 1);
        }
        basics.addCell(characteristics);

        final PdfPTable skills = table(2);
        section(skills, label("skills"), 2);
        final List<Skill> sortedSkills = SkillFactory.getInstance().getElements().stream()
                .sorted(Comparator.comparing(skill -> skill.getName().getTranslatedText())).collect(Collectors.toList());
        for (final Skill skill : sortedSkills) {
            text(skills, skill.getNameRepresentation(), 1);
            if (player == null) {
                text(skills, "___", 1);
            } else {
                int skillValue;
                try {
                    skillValue = player.getSkillValue(skill);
                } catch (MaxValueExceededException e) {
                    skillValue = e.getMaxValue();
                }
                text(skills, String.valueOf(skillValue), 1);
            }
        }
        basics.addCell(skills);
        result.addCell(basics);

        section(result, label("resistance"), 1);
        text(result, value(label("bodyResistance"), player == null ? null : player.getBodyResistance()) + "   "
                + value(label("mindResistance"), player == null ? null : player.getMindResistance()) + "   "
                + value(label("spiritResistance"), player == null ? null : player.getSpiritResistance()), 1);
        text(result, value(label("vitality"), player == null ? null : player.getVitalityValue()) + "   "
                + value(label("bank"), player == null ? null : player.getBank()) + "   "
                + value(label("surges"), player == null ? null : player.getSurgesRating() + "/" + player.getSurgesNumber())
                + "   " + value(label("revivals"), player == null ? null
                : player.getRevivalsRating() + "/" + player.getRevivalsNumber()), 1);

        section(result, label("capabilities"), 1);
        text(result, player == null ? "________________________________________" : player.getCapabilitiesWithSpecialization().stream()
                .map(capability -> capability.getNameRepresentation()).sorted().collect(Collectors.joining(", ")), 1);
        section(result, label("perks"), 1);
        text(result, player == null ? "________________________________________" : player.getPerks().stream()
                .map(perk -> perk.getNameRepresentation()).sorted().collect(Collectors.joining(", ")), 1);
        if (player != null && player.getFaction() != null && (player.getFaction().get().getBlessing() != null
                || player.getFaction().get().getCurse() != null)) {
            section(result, label("blessingTable"), 1);
            final String blessing = player.getFaction().get().getBlessing() == null ? ""
                    : player.getFaction().get().getBlessing().getNameRepresentation();
            final String curse = player.getFaction().get().getCurse() == null ? ""
                    : player.getFaction().get().getCurse().getNameRepresentation();
            text(result, blessing + (!blessing.isEmpty() && !curse.isEmpty() ? " / " : "") + curse, 1);
        }

        section(result, label("weapons"), 1);
        if (player == null || player.getWeapons().isEmpty()) {
            text(result, "________________________________________", 1);
        } else {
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
                text(result, description.toString(), 1);
            }
        }
        section(result, label("armor"), 1);
        if (player == null || player.getBestArmor() == null) {
            text(result, "________________________________________", 1);
        } else {
            text(result, player.getBestArmor().getNameRepresentation() + " — " + label("armorRating") + " "
                    + Resistance.getBonus(ResistanceType.BODY, player.getBestArmor()), 1);
        }
        if (player != null && player.getBestShield() != null) {
            text(result, player.getBestShield().getNameRepresentation() + " "
                    + player.getBestShield().getImpact() + "/" + player.getBestShield().getForce()
                    + " (" + player.getBestShield().getHits() + " " + label("shieldHits") + ")", 1);
        }
        if (player != null && !player.getCyberdevices().isEmpty()) {
            section(result, label("cyberdevices"), 1);
            text(result, player.getCyberdevices().stream().map(device -> device.getNameRepresentation())
                    .sorted().collect(Collectors.joining(", ")), 1);
        }
        if (player != null && (player.getOccultismLevel(OccultismTypeFactory.getPsi()) > 0
                || player.getOccultismLevel(OccultismTypeFactory.getTheurgy()) > 0
                || !player.getSelectedPowers().isEmpty())) {
            section(result, label("occultism"), 1);
            if (player.getOccultismLevel(OccultismTypeFactory.getPsi()) > 0) {
                text(result, value(label("psi"), player.getOccultismLevel(OccultismTypeFactory.getPsi())) + "   "
                        + value(label("urge"), player.getDarkSideLevel(OccultismTypeFactory.getPsi())), 1);
            }
            if (player.getOccultismLevel(OccultismTypeFactory.getTheurgy()) > 0) {
                text(result, value(label("theurgy"), player.getOccultismLevel(OccultismTypeFactory.getTheurgy())) + "   "
                        + value(label("hubris"), player.getDarkSideLevel(OccultismTypeFactory.getTheurgy())), 1);
            }
            for (final String pathId : player.getSelectedPowers().keySet().stream().sorted().toList()) {
                final String powers = player.getSelectedPowers().get(pathId).stream()
                        .sorted(Comparator.comparing(power -> power.getNameRepresentation()))
                        .map(power -> power.getNameRepresentation() + " (" + power.getOccultismLevel() + ")")
                        .collect(Collectors.joining(", "));
                text(result, OccultismPathFactory.getInstance().getElement(pathId).getNameRepresentation()
                        + ": " + powers, 1);
            }
        }
        return result;
    }

    @Override
    protected void createCharacterPDF(Document document, CharacterPlayer player)
            throws DocumentException, InvalidXmlElementException {
        document.add(createCharacterContent(player));
    }

    @Override
    protected void addDocumentWriterEvents(PdfWriter writer) {
        writer.setPageEvent(new SheetBackgroundEvent());
    }
}
