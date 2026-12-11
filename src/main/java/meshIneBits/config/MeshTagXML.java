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

package meshIneBits.config;

/**
 * Contain Xml tags for object {@link meshIneBits.Mesh}
 */
public class MeshTagXML {

  public static final String MESH_START = "mesh";
  public static final String MESH_NAME = "name";
  public static final String DATE = "date";

  public static final String MESH_CONFIG = "config";
  public static final String BIT_DIMENSION = "dimension-bit";
  public static final String BIT_HEIGHT = "height";
  public static final String BIT_WIDTH = "width";
  public static final String BIT_LENGTH = "length";

  public static final String PART_SKIRT = "part-skirt";
  public static final String PART_SKIRT_HEIGHT = "height";
  public static final String PART_SKIRT_RADIUS = "radius";


  public static final String LAYER = "layer";
  public static final String LAYER_HEIGHT = "layer-height";
  public static final String MOVE_WORKING_SPACE = "move-working-space";
  public static final String GO_TO = "go-to";
  public static final String RETURN = "return";

  public static final String BIT = "bit";
  public static final String BIT_ID = "id-bit";
  public static final String CUT_BIT = "cutting";
  public static final String NO_CUT_BIT = "no-cutting";
  public static final String CUT_PATHS = "cut-paths";
  public static final String MOVE_TO_POSITION = "move-to";
  public static final String CUT_TO_POSITION = "cut-to";

  public static final String SUB_BIT = "sub-bit";
  public static final String SUB_BIT_ID = "id";
  public static final String BATCH = "batch";
  public static final String BATCH_NUMBER = "batch-number";
  public static final String NUMBER_OF_BITS = "number-of-bits";
  public static final String PLATE = "plate";
  public static final String SLOT = "slot";
  public static final String POSITION_BIT_COORDINATE = "grip-center";
  public static final String POSITION_MESH_COORDINATE = "pos-in-layer";
  public static final String ROTATION_SUB_BIT = "rotation";
  public static final String POINT = "point";
  public static final String POINT_ID = "id";
  public static final String ROTATION_SUB_BIT_SECOND = "ref-line-rot";

  public static final String COORDINATE_X = "x";
  public static final String COORDINATE_Y = "y";

  public static final String FALL_TYPE = "fall-type";
  public static final String CHUTE_TYPE = "chute";
  public static final String DROP = "drop";

  public static final String IN_CUP = "in-cup";
  public static final String NO_CUP = "no-cup";
  public static final String PULL_OUT_FROM_CUT_TOP = "pull-out-from-cut-top";
  public static final String PULL_OUT_FROM_CUT_BOTTOM = "pull-out-from-cut-bottom";
  public static final String PULL_OUT_FROM_CUT_TIP = "pull-out-from-cut-tip";

  public static final String TRASH_TO_SHAKE_OFF = "trash-to-shake-off";
  public static final String SUBBIT_AT_EXCHANGE = "subbit-at-exchange";

  public static final String GET_SUBBIT_AT_X = "get-subbit-at-x";
  public static final String GET_SUBBIT_AT_Y = "get-subbit-at-y";

}
