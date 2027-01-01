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
package org.javad.stamp.pdf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.io.ByteArrayOutputStream;
import java.util.List;

import org.javad.pdf.OutputBounds;
import org.javad.pdf.model.PageConfiguration;
import org.javad.pdf.util.PdfUtil;
import org.javad.stamp.pdf.SetTenant.Orientation;
import org.javad.stamp.pdf.StampBox.SetTenantPosition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.itextpdf.text.Document;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfWriter;

public class SetTenantTest {

    private static final float TOLERANCE = 0.01f;
    private PageConfiguration configuration;

    @BeforeEach
    public void setUp() {
        configuration = new PageConfiguration("test");
        configuration.setHorizontalSpacing(4.0f);
        configuration.setVerticalSpacing(4.0f);
    }

    private StampBox createStamp(int widthMm, int heightMm) {
        StampBox box = new StampBox(configuration);
        box.setWidth(widthMm);
        box.setHeight(heightMm);
        box.setDenomination("10m");
        box.setDescription("Test");
        box.setCatalogueNumber("1");
        return box;
    }

    @Test
    public void testTwoHorizontalStampsBoxWidthAndSeparatorPosition() throws Exception {
        SetTenant setTenant = spy(new SetTenant(configuration));
        setTenant.setOrientation(Orientation.HORIZONTAL);
        setTenant.setX(100.0f);
        setTenant.setY(200.0f);
        setTenant.addStamp(createStamp(25, 30));
        setTenant.addStamp(createStamp(25, 30));

        assertEquals(SetTenantPosition.first, setTenant.getStamps().get(0).getSetTenantPosition());
        assertEquals(SetTenantPosition.last, setTenant.getStamps().get(1).getSetTenantPosition());

        Document document = new Document(PageSize.LETTER);
        PdfWriter writer = PdfWriter.getInstance(document, new ByteArrayOutputStream());
        document.open();
        try {
            PdfContentByte content = writer.getDirectContent();
            OutputBounds bounds = setTenant.generate(content);

            assertEquals(PdfUtil.convertFromMillimeters(54.0f), bounds.getWidth(), TOLERANCE,
                    "Two 25mm horizontal stamps with 4mm spacing should have 54mm outer width");

            ArgumentCaptor<Float> xCaptor = ArgumentCaptor.forClass(Float.class);
            verify(setTenant, times(1)).drawSeparator(any(PdfContentByte.class), xCaptor.capture(), anyFloat(), anyFloat(), anyFloat());

            assertEquals(100.0f + PdfUtil.convertFromMillimeters(27.0f), xCaptor.getValue(), TOLERANCE,
                    "Vertical separator for two 25mm stamps should be drawn at 27mm from left edge");
        } finally {
            document.close();
        }
    }

    @Test
    public void testThreeHorizontalStampsBoxWidthAndSeparatorPositions() throws Exception {
        SetTenant setTenant = spy(new SetTenant(configuration));
        setTenant.setOrientation(Orientation.HORIZONTAL);
        setTenant.setX(100.0f);
        setTenant.setY(200.0f);
        setTenant.addStamp(createStamp(25, 30));
        setTenant.addStamp(createStamp(25, 30));
        setTenant.addStamp(createStamp(25, 30));

        assertEquals(SetTenantPosition.first, setTenant.getStamps().get(0).getSetTenantPosition());
        assertEquals(SetTenantPosition.middle, setTenant.getStamps().get(1).getSetTenantPosition());
        assertEquals(SetTenantPosition.last, setTenant.getStamps().get(2).getSetTenantPosition());

        Document document = new Document(PageSize.LETTER);
        PdfWriter writer = PdfWriter.getInstance(document, new ByteArrayOutputStream());
        document.open();
        try {
            PdfContentByte content = writer.getDirectContent();
            OutputBounds bounds = setTenant.generate(content);

            assertEquals(PdfUtil.convertFromMillimeters(79.0f), bounds.getWidth(), TOLERANCE,
                    "Three 25mm horizontal stamps with 4mm spacing should have 79mm outer width");

            ArgumentCaptor<Float> xCaptor = ArgumentCaptor.forClass(Float.class);
            verify(setTenant, times(2)).drawSeparator(any(PdfContentByte.class), xCaptor.capture(), anyFloat(), anyFloat(), anyFloat());

            List<Float> separatorXs = xCaptor.getAllValues();
            assertEquals(100.0f + PdfUtil.convertFromMillimeters(27.0f), separatorXs.get(0), TOLERANCE,
                    "First vertical separator for three 25mm stamps should be at 27mm from left edge");
            assertEquals(100.0f + PdfUtil.convertFromMillimeters(52.0f), separatorXs.get(1), TOLERANCE,
                    "Second vertical separator for three 25mm stamps should be at 52mm from left edge");
        } finally {
            document.close();
        }
    }

    @Test
    public void testHorizontalLegacyRendersRightToLeft() throws Exception {
        SetTenant setTenant = new SetTenant(configuration);
        setTenant.setOrientation(Orientation.HORIZONTAL);
        setTenant.setX(100.0f);
        setTenant.setY(200.0f);
        StampBox s1 = createStamp(25, 30);
        s1.setDenomination("1pf");
        StampBox s2 = createStamp(25, 30);
        s2.setDenomination("2pf");
        StampBox s3 = createStamp(25, 30);
        s3.setDenomination("3pf");
        setTenant.addStamp(s1);
        setTenant.addStamp(s2);
        setTenant.addStamp(s3);

        Document document = new Document(PageSize.LETTER);
        PdfWriter writer = PdfWriter.getInstance(document, new ByteArrayOutputStream());
        document.open();
        try {
            setTenant.generate(writer.getDirectContent());
            assertEquals(100.0f, s3.getX(), TOLERANCE, "Legacy horizontal should place 3rd stamp on the left");
            assertEquals(100.0f + PdfUtil.convertFromMillimeters(27.0f), s2.getX(), TOLERANCE, "Legacy horizontal should place 2nd stamp in the middle");
            assertEquals(100.0f + PdfUtil.convertFromMillimeters(52.0f), s1.getX(), TOLERANCE, "Legacy horizontal should place 1st stamp on the right");
        } finally {
            document.close();
        }
    }

    @Test
    public void testHorizontal2RendersLeftToRightWithExpectedSeparators() throws Exception {
        SetTenant setTenant = spy(new SetTenant(configuration));
        setTenant.setOrientation(Orientation.HORIZONTAL_2);
        setTenant.setX(100.0f);
        setTenant.setY(200.0f);
        StampBox s1 = createStamp(20, 30);
        s1.setDenomination("1pf");
        StampBox s2 = createStamp(25, 30);
        s2.setDenomination("2pf");
        StampBox s3 = createStamp(30, 30);
        s3.setDenomination("3pf");
        setTenant.addStamp(s1);
        setTenant.addStamp(s2);
        setTenant.addStamp(s3);

        Document document = new Document(PageSize.LETTER);
        PdfWriter writer = PdfWriter.getInstance(document, new ByteArrayOutputStream());
        document.open();
        try {
            OutputBounds bounds = setTenant.generate(writer.getDirectContent());

            assertEquals(PdfUtil.convertFromMillimeters(79.0f), bounds.getWidth(), TOLERANCE,
                    "20mm + 25mm + 30mm stamps with 4mm spacing should have 79mm outer width");
            assertEquals(100.0f, s1.getX(), TOLERANCE, "horizontal-2 should place 1st stamp on the left");
            assertEquals(100.0f + PdfUtil.convertFromMillimeters(22.0f), s2.getX(), TOLERANCE, "horizontal-2 should place 2nd stamp at 20 + 2 = 22mm");
            assertEquals(100.0f + PdfUtil.convertFromMillimeters(47.0f), s3.getX(), TOLERANCE, "horizontal-2 should place 3rd stamp at 22 + 25 = 47mm");

            ArgumentCaptor<Float> xCaptor = ArgumentCaptor.forClass(Float.class);
            verify(setTenant, times(2)).drawSeparator(any(PdfContentByte.class), xCaptor.capture(), anyFloat(), anyFloat(), anyFloat());

            List<Float> separatorXs = xCaptor.getAllValues();
            assertEquals(100.0f + PdfUtil.convertFromMillimeters(22.0f), separatorXs.get(0), TOLERANCE,
                    "First vertical separator should be at 22mm (after 20mm + 2mm left stamp)");
            assertEquals(100.0f + PdfUtil.convertFromMillimeters(47.0f), separatorXs.get(1), TOLERANCE,
                    "Second vertical separator should be at 47mm (after 22mm + 25mm middle stamp)");
        } finally {
            document.close();
        }
    }
}
