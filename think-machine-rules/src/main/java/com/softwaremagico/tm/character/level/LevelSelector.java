package com.softwaremagico.tm.character.level;

/*-
 * #%L
 * Think Machine 4E (Rules)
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

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.softwaremagico.tm.character.CharacterDefinitionStepSelection;
import com.softwaremagico.tm.character.CharacterPlayer;
import com.softwaremagico.tm.character.CharacterSelectedElement;
import com.softwaremagico.tm.character.OptionsList;
import com.softwaremagico.tm.character.Selection;
import com.softwaremagico.tm.character.callings.CallingCharacterDefinitionStepSelection;
import com.softwaremagico.tm.character.callings.CallingFactory;
import com.softwaremagico.tm.character.equipment.CharacterSelectedEquipment;
import com.softwaremagico.tm.character.perks.CharacterPerkOptions;
import com.softwaremagico.tm.character.perks.PerkOption;
import com.softwaremagico.tm.character.values.Phase;
import com.softwaremagico.tm.exceptions.InvalidCallingException;
import com.softwaremagico.tm.exceptions.InvalidSelectionException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class LevelSelector extends CharacterDefinitionStepSelection {

    private OptionsList<CharacterSelectedElement> selectedClassPerksOptions;

    private OptionsList<CharacterSelectedElement> selectedCallingPerksOptions;

    private String callingId;

    private int level;

    public LevelSelector() {
        super();
        this.level = 0;
        this.selectedClassPerksOptions = new OptionsList<>(new ArrayList<>());
        this.selectedCallingPerksOptions = new OptionsList<>(new ArrayList<>());
    }

    public LevelSelector(CharacterPlayer characterPlayer, int level) {
        super(characterPlayer, LevelFactory.getInstance().getElement(characterPlayer, level), Phase.LEVEL);
        this.level = level;

        setSelectedClassPerksOptions(Arrays.asList(new CharacterSelectedElement[
                ((Level) super.getCharacterDefinitionStep()).getTotalClassPerksOptions()]));
        for (int i = 0; i < getClassPerksOptions().size(); i++) {
            selectedClassPerksOptions.set(i, new CharacterSelectedElement());
        }

        setSelectedCallingPerksOptions(Arrays.asList(new CharacterSelectedElement[
                ((Level) super.getCharacterDefinitionStep()).getTotalCallingPerksOptions()]));
        for (int i = 0; i < getCallingPerksOptions().size(); i++) {
            selectedCallingPerksOptions.set(i, new CharacterSelectedElement());
        }
        characterPlayer.getCacheManager().reset();
        setListeners();
    }

    @JsonProperty("calling")
    public String getCallingId() {
        return callingId;
    }

    @JsonIgnore
    public CallingCharacterDefinitionStepSelection getCalling() {
        if (callingId == null) {
            return null;
        }
        return new CallingCharacterDefinitionStepSelection(getCharacterPlayer(), callingId);
    }

    @JsonIgnore
    public void setCalling(String callingId) {
        if (callingId == null || callingId.isBlank()) {
            this.callingId = null;
            getCharacterPlayer().getCacheManager().perksChanged();
            return;
        }

        final CallingCharacterDefinitionStepSelection newCalling = new CallingCharacterDefinitionStepSelection(getCharacterPlayer(), callingId);
        if (CallingFactory.getInstance().getElement(newCalling.getId()).getRestrictions().isRestricted(getCharacterPlayer())) {
            throw new InvalidCallingException("Calling '" + callingId + "' is restricted to the character.");
        }
        this.callingId = callingId;
        getCharacterPlayer().getCacheManager().perksChanged();
    }

    @JsonProperty("calling")
    public void setCallingId(String callingId) {
        if (callingId == null || callingId.isBlank()) {
            this.callingId = null;
        } else {
            this.callingId = callingId;
        }
        if (getCharacterPlayer() != null) {
            getCharacterPlayer().getCacheManager().perksChanged();
        }
    }

    @Override
    public String getId() {
        return "Level" + level;
    }

    @JsonProperty("classPerks")
    public List<CharacterSelectedElement> getSelectedClassPerksOptions() {
        return selectedClassPerksOptions;
    }

    @JsonProperty("classPerks")
    public void setSelectedClassPerksOptions(List<CharacterSelectedElement> selectedClassPerksOptions) {
        this.selectedClassPerksOptions = new OptionsList<>(selectedClassPerksOptions);
    }

    @JsonProperty("callingPerks")
    public List<CharacterSelectedElement> getSelectedCallingPerksOptions() {
        return selectedCallingPerksOptions;
    }

    @JsonProperty("callingPerks")
    public void setSelectedCallingPerksOptions(List<CharacterSelectedElement> selectedCallingPerksOptions) {
        this.selectedCallingPerksOptions = new OptionsList<>(selectedCallingPerksOptions);
    }

    @Override
    public Set<Selection> getSelectedPerks() {
        final Set<Selection> selectedPerks = new HashSet<>();
        if (getSelectedClassPerksOptions() != null) {
            getSelectedClassPerksOptions().forEach(perkOption ->
                    selectedPerks.addAll(perkOption.getSelections().stream().filter(selection -> selection.getId() != null)
                            .collect(Collectors.toSet())));
        }
        if (getSelectedCallingPerksOptions() != null) {
            getSelectedCallingPerksOptions().forEach(perkOption ->
                    selectedPerks.addAll(perkOption.getSelections().stream().filter(selection -> selection.getId() != null)
                            .collect(Collectors.toSet())));
        }
        return selectedPerks;
    }

    @JsonIgnore
    public Level getLevelDefinition() {
        return ((Level) getCharacterDefinitionStep());
    }

    @Override
    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    @JsonIgnore
    public int getExtraSurgeRating() {
        return getLevelDefinition().getExtraSurgeRating();
    }

    @JsonIgnore
    public int getExtraSurgeNumber() {
        return getLevelDefinition().getExtraSurgeNumber();
    }

    @JsonIgnore
    public int getExtraVitality() {
        return getLevelDefinition().getExtraVitality();
    }

    @JsonIgnore
    public int getExtraVPBank() {
        return getLevelDefinition().getExtraVPBank();
    }

    @JsonIgnore
    public int getExtraRevivalRating() {
        return getLevelDefinition().getExtraRevivalRating();
    }

    @JsonIgnore
    public int getExtraRevivalNumber() {
        return getLevelDefinition().getExtraRevivalNumber();
    }

    @Override
    public void setSelectedPerksOptions(List<CharacterSelectedElement> selectedPerksOptions) {
        //Ignored
    }

    @Override
    public void setSelectedMaterialAwards(List<CharacterSelectedEquipment> selectedMaterialAwards) {
        //Ignored
    }


    @Override
    @JsonIgnore
    protected int getCharacteristicTotalPoints() {
        return getLevelDefinition().getCharacteristicsTotalPoints();
    }


    @Override
    @JsonIgnore
    protected int getSkillTotalPoints() {
        return getLevelDefinition().getSkillsTotalPoints();
    }

    @Override
    public void validate() throws InvalidSelectionException {
        if (callingId != null
                && CallingFactory.getInstance().getElement(callingId).getRestrictions().isRestricted(getCharacterPlayer())) {
            throw new InvalidCallingException("Calling '" + callingId + "' is restricted to the character.");
        }
        try {
            super.validate();
            validateClassPerks();
            validateCallingPerks();
        } catch (InvalidSelectionException e) {
            throw new InvalidSelectionException("Error on level '" + getLevel() + "'.", e);
        }
    }

    @JsonIgnore
    public List<CharacterPerkOptions> getClassPerksOptions() {
        final List<CharacterPerkOptions> classPerksOptions = new ArrayList<>();
        for (int i = 0; i < ((Level) getCharacterDefinitionStep()).getTotalClassPerksOptions(); i++) {
            classPerksOptions.add(new CharacterPerkOptions(((Level) getCharacterDefinitionStep()).getClassPerksOptions()));
        }
        return classPerksOptions;
    }

    @JsonIgnore
    public List<CharacterPerkOptions> getFinalClassPerksOptions() {
        return getCharacterDefinitionStep().getCharacterAvailablePerksOptions(new ArrayList<>(getClassPerksOptions()));
    }

    @JsonIgnore
    public List<CharacterPerkOptions> getNotRepeatedClassPerksOptions() {
        final List<CharacterPerkOptions> callingPerksOptions = new ArrayList<>();
        final Set<PerkOption> perkOptions = ((Level) getCharacterDefinitionStep()).getClassPerksOptions();

        final Set<Selection> originalSelections = getOriginalSelection(perkOptions);
        final Set<Selection> availableSelections = getAvailableSelections(originalSelections, getLevel());

        final CharacterPerkOptions characterPerkOptions = new CharacterPerkOptions(perkOptions, availableSelections);
        characterPerkOptions.setTotalOptions(((Level) super.getCharacterDefinitionStep()).getTotalClassPerksOptions());
        callingPerksOptions.add(characterPerkOptions);
        return callingPerksOptions;
    }

    @Override
    @JsonIgnore
    public List<CharacterPerkOptions> getNotSelectedPerksOptions(boolean addStandardPerksIfEmpty) {
        return new ArrayList<>();
    }

    @JsonIgnore
    public List<CharacterPerkOptions> getCallingPerksOptions() {
        final List<CharacterPerkOptions> callingPerksOptions = new ArrayList<>();
        for (int i = 0; i < ((Level) getCharacterDefinitionStep()).getTotalCallingPerksOptions(); i++) {
            callingPerksOptions.add(new CharacterPerkOptions(((Level) getCharacterDefinitionStep()).getCallingPerksOptions()));
        }
        return callingPerksOptions;
    }

    @JsonIgnore
    public List<CharacterPerkOptions> getFinalCallingPerksOptions() {
        return getCharacterDefinitionStep().getCharacterAvailablePerksOptions(new ArrayList<>(getCallingPerksOptions()));
    }

    @JsonIgnore
    public List<CharacterPerkOptions> getNotRepeatedCallingPerksOptions() {
        final List<CharacterPerkOptions> callingPerksOptions = new ArrayList<>();
        final Set<PerkOption> perkOptions = ((Level) getCharacterDefinitionStep()).getCallingPerksOptions();

        final Set<Selection> originalSelections = getOriginalSelection(perkOptions);
        final Set<Selection> availableSelections = getAvailableSelections(originalSelections, getLevel());

        final CharacterPerkOptions characterPerkOptions = new CharacterPerkOptions(perkOptions, availableSelections);
        characterPerkOptions.setTotalOptions(((Level) super.getCharacterDefinitionStep()).getTotalCallingPerksOptions());
        callingPerksOptions.add(characterPerkOptions);
        return callingPerksOptions;
    }


    protected void validateClassPerks() {
        validatePerks(selectedClassPerksOptions, getNotRepeatedClassPerksOptions(), getFinalClassPerksOptions());
    }

    protected void validateCallingPerks() {
        validatePerks(selectedCallingPerksOptions, getNotRepeatedCallingPerksOptions(), getFinalCallingPerksOptions());
    }

    @Override
    @JsonIgnore
    public List<CharacterSelectedElement> getSelectedPerksOptions() {
        final List<CharacterSelectedElement> selectedPerksOptions = new ArrayList<>();
        selectedPerksOptions.addAll(getSelectedClassPerksOptions());
        selectedPerksOptions.addAll(getSelectedCallingPerksOptions());
        return selectedPerksOptions;
    }

    @Override
    protected void setListeners() {
        super.setListeners();
        if (selectedClassPerksOptions != null) {
            selectedClassPerksOptions.addSelectionAddedListeners(() -> getCharacterPlayer().getCacheManager().perksChanged());
        }
        if (selectedCallingPerksOptions != null) {
            selectedCallingPerksOptions.addSelectionAddedListeners(() -> getCharacterPlayer().getCacheManager().perksChanged());
        }
    }
}
