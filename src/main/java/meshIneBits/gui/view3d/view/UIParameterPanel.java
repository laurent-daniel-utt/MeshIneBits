/*------------------------------------------------------------------------------
 -  MeshIneBits is a Java software to disintegrate a 3d mesh (model in .stl)
 -  into a network of standard parts (called "Bits").
 -
 -  Copyright (C) 2015-2026 DANIEL Laurent.
 -  Copyright (C) 2015 Cédric Siourakhan
 -  Copyright (C) 2016 Gabriel Magny
 -  Copyright (C) 2016  CASSARD Thibault & GOUJU Nicolas.
 -  Copyright (C) 2017-2018  TRAN Quoc Nhat Han.
 -  Copyright (C) 2018 VALLON Benjamin.
 -  Copyright (C) 2018 LORIMER Campbell.
 -  Copyright (C) 2018 D'AUTUME Christian.
 -  Copyright (C) 2019 DURINGER Nathan (Tests).
 -  Copyright (C) 2020-2021 CLAIRIS Etienne & RUSSO André.
 -  Copyright (C) 2020-2021 DO Quang Bao.
 -  Copyright (C) 2021 VANNIYASINGAM Mithulan.
 -  Copyright (C) 2021  Quang Long
 -  Copyright (C) 2022 Mhamad Atlab
 -  Copyright (C) 2022 Majed Hlaihel
 -  Copyright (C) 2026 Aymeric Sirejol
 -  Copyright (C) 2026 Hugo BENOIT
 -
 -  This program is free software: you can redistribute it and/or modify
 -  it under the terms of the GNU General Public License as published by
 -  the Free Software Foundation, either version 3 of the License, or
 -  (at your option) any later version.
 -
 -  This program is distributed in the hope that it will be useful,
 -  but WITHOUT ANY WARRANTY; without even the implied warranty of
 -  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 -  GNU General Public License for more details.
 -
 -  You should have received a copy of the GNU General Public License
 -  along with this program. If not, see <https://www.gnu.org/licenses/>.
 -----------------------------------------------------------------------------*/

package meshIneBits.gui.view3d.view;

import controlP5.ControlEvent;
import controlP5.ControlP5;
import meshIneBits.util.CustomLogger;
import processing.core.PApplet;
import processing.core.PFont;

/**
 * ControlP5 panel embedded in a parent {@link PApplet} (no separate OS window).
 */
public abstract class UIParameterPanel {

  protected final PApplet parent;
  protected final ControlP5 control;
  protected float originX;
  protected float originY;
  protected float panelWidth;
  protected float panelHeight;
  protected final CustomLogger logger;

  private UIPWListener listener;

  protected UIParameterPanel(PApplet parent, ControlP5 control, UIPWListener listener,
      float originX, float originY, float panelWidth, float panelHeight) {
    this.parent = parent;
    this.control = control;
    this.listener = listener;
    this.originX = originX;
    this.originY = originY;
    this.panelWidth = panelWidth;
    this.panelHeight = panelHeight;
    this.logger = new CustomLogger(getClass());
  }

  protected abstract void generateButton();

  protected abstract void updateButton();

  /** Reposition controllers after the panel bounds change (e.g. window resize). */
  protected abstract void relayout();

  public abstract void controlEvent(ControlEvent theEvent);

  public abstract void onOpen();

  public abstract void onClose();

  public void init() {
    generateButton();
    onOpen();
  }

  public void layout(float originX, float originY, float panelWidth, float panelHeight) {
    this.originX = originX;
    this.originY = originY;
    this.panelWidth = panelWidth;
    this.panelHeight = panelHeight;
    relayout();
    control.setPosition(Math.round(originX), Math.round(originY));
  }

  public void close() {
    onClose();
    listener = null;
  }

  public UIPWListener getListener() {
    return listener;
  }

  public void setListener(UIPWListener listener) {
    this.listener = listener;
  }

  public ControlP5 getControl() {
    return control;
  }

  public float getOriginX() {
    return originX;
  }

  public float getOriginY() {
    return originY;
  }

  public float getPanelWidth() {
    return panelWidth;
  }

  public float getPanelHeight() {
    return panelHeight;
  }

  /** True when screen coordinates fall inside this panel bounds. */
  public boolean containsPoint(float x, float y) {
    return x >= originX && x < originX + panelWidth
        && y >= originY && y < originY + panelHeight;
  }

  protected int panelSizeW(float ratioOfWidth) {
    return Math.max(1, Math.round(panelWidth * ratioOfWidth));
  }

  protected int panelSizeH(float ratioOfHeight) {
    return Math.max(1, Math.round(panelHeight * ratioOfHeight));
  }

  /** Panel-local X for ControlP5 (screen offset is set on the ControlP5 instance). */
  protected float px(float ratioOfWidth) {
    return ratioOfWidth * panelWidth;
  }

  /** Panel-local Y for ControlP5 (screen offset is set on the ControlP5 instance). */
  protected float py(float ratioOfHeight) {
    return ratioOfHeight * panelHeight;
  }

  /** Keep a widget's X within this panel's local coordinate space. */
  protected float clampLocalX(float x, float elementWidth) {
    return Math.max(0, Math.min(x, panelWidth - elementWidth));
  }

  protected PFont createFont(String name, float size) {
    return parent.createFont(name, size);
  }

  protected PFont createFont(String name, float size, boolean smooth) {
    return parent.createFont(name, size, smooth);
  }

  protected int color(float v1, float v2, float v3) {
    return parent.color(v1, v2, v3);
  }

  protected int color(float gray) {
    return parent.color(gray);
  }

  protected int color(float gray, float alpha) {
    return parent.color(gray, alpha);
  }

  protected int mouseX() {
    return parent.mouseX;
  }

  protected int mouseY() {
    return parent.mouseY;
  }

  protected int pmouseX() {
    return parent.pmouseX;
  }

  protected int pmouseY() {
    return parent.pmouseY;
  }

  protected void println(String msg) {
    PApplet.println(msg);
  }
}
