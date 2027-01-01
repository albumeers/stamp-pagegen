/*
   Copyright 2027 Jason Drake (jadrake75@gmail.com)

   Licensed under the Apache License, Version 2.0 (the "License");
   you may not use this file except in compliance with the License.
   You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
 */
package org.javad.stamp.xml;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.javad.pdf.model.PageConfiguration;
import org.javad.stamp.pdf.SetTenant;
import org.javad.stamp.pdf.StampBox.SetTenantPosition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

public class SetTenantParserTest {

    private SetTenantParser parser;
    private PageConfiguration configuration;
    private DocumentBuilder documentBuilder;

    @BeforeEach
    public void setUp() throws Exception {
        parser = new SetTenantParser();
        configuration = new PageConfiguration("test");
        configuration.setHorizontalSpacing(4.0f);
        configuration.setVerticalSpacing(4.0f);

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setIgnoringComments(true);
        factory.setIgnoringElementContentWhitespace(true);
        documentBuilder = factory.newDocumentBuilder();
    }

    private Element parseXmlElement(String xmlString) throws Exception {
        ByteArrayInputStream is = new ByteArrayInputStream(xmlString.getBytes(StandardCharsets.UTF_8));
        Document doc = documentBuilder.parse(is);
        return doc.getDocumentElement();
    }

    @Test
    public void testParseTwoStampsWithIndentedXmlAssignsFirstAndLast() throws Exception {
        String xml = "<set-tenant orientation=\"horizontal\">\n"
                + "    <s>\"25 30\" \"10m\" \"Blackish Orange-Brown\" \"on White Brown\" \"- (203 b p)\"</s>\n"
                + "    <s>\"25 30\" \"10m\" \"Blackish Orange-Brown\" \"on White Brown\" \"- (203 b p)\"</s>\n"
                + "</set-tenant>";

        SetTenant setTenant = parser.parse(parseXmlElement(xml), configuration);
        assertNotNull(setTenant);
        assertEquals(2, setTenant.getStamps().size());
        assertEquals(50, setTenant.getWidth());
        assertEquals(SetTenantPosition.first, setTenant.getStamps().get(0).getSetTenantPosition());
        assertEquals(SetTenantPosition.last, setTenant.getStamps().get(1).getSetTenantPosition());
    }

    @Test
    public void testParseThreeStampsWithIndentedXmlAssignsFirstMiddleLast() throws Exception {
        String xml = "<set-tenant orientation=\"horizontal\">\n"
                + "    <s>\"25 30\" \"10m\" \"Stamp 1\" \"\" \"1\"</s>\n"
                + "    <s>\"25 30\" \"10m\" \"Stamp 2\" \"\" \"2\"</s>\n"
                + "    <s>\"25 30\" \"10m\" \"Stamp 3\" \"\" \"3\"</s>\n"
                + "</set-tenant>";

        SetTenant setTenant = parser.parse(parseXmlElement(xml), configuration);
        assertNotNull(setTenant);
        assertEquals(3, setTenant.getStamps().size());
        assertEquals(75, setTenant.getWidth());
        assertEquals(SetTenantPosition.first, setTenant.getStamps().get(0).getSetTenantPosition());
        assertEquals(SetTenantPosition.middle, setTenant.getStamps().get(1).getSetTenantPosition());
        assertEquals(SetTenantPosition.last, setTenant.getStamps().get(2).getSetTenantPosition());
    }

    @Test
    public void testParseHorizontal2Orientation() throws Exception {
        String xml = "<set-tenant orientation=\"horizontal-2\">\n"
                + "    <s>\"25 31\" \"1pf\" \"Blue\" \"\" \"- (204 a p)\"</s>\n"
                + "    <s>\"25 31\" \"2pf\" \"Red\" \"\" \"- (204 a p)\"</s>\n"
                + "    <s>\"25 31\" \"3pf\" \"Red\" \"\" \"- (204 a p)\"</s>\n"
                + "</set-tenant>";

        SetTenant setTenant = parser.parse(parseXmlElement(xml), configuration);
        assertNotNull(setTenant);
        assertEquals(SetTenant.Orientation.HORIZONTAL_2, setTenant.getOrientation());
        assertEquals(3, setTenant.getStamps().size());
        assertEquals("1pf", setTenant.getStamps().get(0).getDenomination());
        assertEquals("2pf", setTenant.getStamps().get(1).getDenomination());
        assertEquals("3pf", setTenant.getStamps().get(2).getDenomination());
    }
}
