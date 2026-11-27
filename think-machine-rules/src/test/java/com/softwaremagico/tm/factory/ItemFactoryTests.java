package com.softwaremagico.tm.factory;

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

import com.softwaremagico.tm.character.equipment.item.ItemFactory;
import com.softwaremagico.tm.exceptions.InvalidXmlElementException;
import com.softwaremagico.tm.file.modules.ModuleManager;
import com.softwaremagico.tm.random.definition.ProbabilityMultiplier;
import org.testng.Assert;
import org.testng.annotations.Test;

@Test(groups = {"itemFactory"})
public class ItemFactoryTests extends FactoryTest {

    // 127 base items + 3 from Imperial Dossier - Charioteers Guild + 3 from Vuldrok Space.
    private static final int DEFINED_ITEMS = 133;

    @Test
    public void readItems() throws InvalidXmlElementException {
        Assert.assertEquals(ItemFactory.getInstance().getElements().size(), DEFINED_ITEMS);
    }

    @Test
    public void itemsReloadWhenModulesChange() {
        final int allItems = ItemFactory.getInstance().getElements().size();
        try {
            ModuleManager.disableModule(ModuleManager.FADING_SUNS_PLAYER_GUIDE_MODULE);
            ModuleManager.resetModules();
            Assert.assertTrue(ItemFactory.getInstance().getElements().size() < allItems);
        } finally {
            ModuleManager.enableModule(ModuleManager.FADING_SUNS_PLAYER_GUIDE_MODULE);
            ModuleManager.resetModules();
        }
        Assert.assertEquals(ItemFactory.getInstance().getElements().size(), allItems);
    }

    @Test
    public void getItemValues() throws InvalidXmlElementException {
        Assert.assertEquals((int) ItemFactory.getInstance().getElement("estheticOrb").getTechLevel(), 6);
    }

    @Test
    public void getTechCompulsion() throws InvalidXmlElementException {
        Assert.assertEquals(ItemFactory.getInstance().getElement("multitool").getTechCompulsion(), "industrious");
    }

    @Test
    public void imperialDossierRelicsAreMythic() throws InvalidXmlElementException {
        Assert.assertEquals(ItemFactory.getInstance().getElement("tizonaRelic")
                .getRandomDefinition().getProbabilityMultiplier(), ProbabilityMultiplier.MYTHIC);
        Assert.assertEquals(ItemFactory.getInstance().getElement("boneCandleRelic")
                .getRandomDefinition().getProbabilityMultiplier(), ProbabilityMultiplier.MYTHIC);
    }

    @Test
    public void imperialDossierRelicsAreRestrictedToBrotherBattle() throws InvalidXmlElementException {
        final var tizonaRelic = ItemFactory.getInstance().getElement("tizonaRelic");
        Assert.assertTrue(tizonaRelic.getRestrictions().getRestrictedToFactions().contains("brotherBattle"));
        Assert.assertTrue(tizonaRelic.getRestrictions().getRestrictedToCallings().contains("brotherBattle"));
    }
}
