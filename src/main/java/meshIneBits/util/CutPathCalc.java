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

package meshIneBits.util;

import java.awt.geom.*;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;
import meshIneBits.Bit2D;
import meshIneBits.config.CraftConfig;

public class CutPathCalc {

  public static final CutPathCalc instance = new CutPathCalc();

  public Vector<Path2D> calcCutPathFrom(Bit2D bit2D) {
    Vector<Path2D> cutPaths = new Vector<>();
    Vector<Vector<Segment2D>> polygons = AreaTool.getSegmentsFrom(bit2D.getAreaCB());
    // Define 4 corners
    /* Previous way to set the corners, don't allow for proper removal of the natural bit's edges from the cut path
    Vector2 cornerUpRight   = new Vector2(CraftConfig.lengthFull / 2.0, -CraftConfig.bitWidth / 2.0);
    Vector2 cornerDownRight = new Vector2(cornerUpRight.x, cornerUpRight.y + bit2D.getWidth());
    Vector2 cornerUpLeft    = new Vector2(cornerUpRight.x - bit2D.getLength(), cornerUpRight.y);
    Vector2 cornerDownLeft  = new Vector2(cornerDownRight.x - bit2D.getLength(), cornerDownRight.y);
     */

    // The 4 corners are the natural edges of a full bit that we want out of the subbit's cut path
    Vector2 cornerUpRight   = new Vector2(CraftConfig.lengthFull / 2.0, -CraftConfig.bitWidth / 2.0);
    Vector2 cornerDownRight = new Vector2(cornerUpRight.x, cornerUpRight.y + CraftConfig.bitWidth);
    Vector2 cornerUpLeft    = new Vector2(cornerUpRight.x - CraftConfig.lengthFull, cornerUpRight.y);
    Vector2 cornerDownLeft  = new Vector2(cornerDownRight.x - CraftConfig.lengthFull, cornerDownRight.y);

    // Define 4 sides
    Segment2D sideTop     = new Segment2D(cornerUpLeft, cornerUpRight);
    Segment2D sideBottom  = new Segment2D(cornerDownLeft, cornerDownRight);
    Segment2D sideRight   = new Segment2D(cornerUpRight, cornerDownRight);
    Segment2D sideLeft    = new Segment2D(cornerUpLeft, cornerDownLeft);

    //will make sure that the cutpath of the shape will start by a point located on the full bit's edge to get an accessible path.
    polygons = startCutpathsWithAccessiblePoint(polygons);

    // Check cut path
    // If and edge lives on sides of the bit
    // We remove it
    polygons.forEach(polygon -> {
          polygon.removeIf(
        edge -> sideBottom.contains(edge)
            || sideLeft.contains(edge)
            || sideRight.contains(edge)
            || sideTop.contains(edge));
    });

    // After filter out the edges on sides
    // We form cut paths from these polygons
    // Each polygon may contain multiple cut paths
    for (Vector<Segment2D> polygon : polygons) {
      if (polygon.isEmpty()) {
        continue;
      }
      Path2D cutPath2D = new Path2D.Double();
      Vector<Path2D> cutPaths2D = new Vector<>();
      for (int i = 0; i < polygon.size(); i++) {
        Segment2D currentEdge = polygon.get(i);
        if (i == 0 || !(currentEdge.start.asGoodAsEqual(polygon.get(i - 1).end))) {
          cutPath2D.moveTo(currentEdge.start.x, currentEdge.start.y);
        }
        cutPath2D.lineTo(currentEdge.end.x, currentEdge.end.y);
        if ((currentEdge.end.isOnSegment(sideBottom) || currentEdge.end.isOnSegment(sideTop) || currentEdge.end.isOnSegment(sideRight))
            && currentEdge != polygon.getLast()) {
          cutPath2D.moveTo(currentEdge.end.x, currentEdge.end.y);
        }
      }
      // Finish the last cut path
      cutPath2D = organizeOrderCutInPath2D(cutPath2D);
      cutPaths2D.add(cutPath2D);
      cutPaths.addAll(cutPaths2D);
    }
    sortCutPath(cutPaths);
    return cutPaths;
  }

  /**
   * This method is used to order the position of the {@link Path2D} in the {@link Vector list}
   *
   * @param cutPaths {@link Vector list} of cut paths
   */
  public void sortCutPath(Vector<Path2D> cutPaths) {
    //printCutPath(cutPaths);
    cutPaths.sort((path1, path2) -> {
      Path2D path1Clone = (Path2D) path1.clone();
      Point2D currentPoint1Start = path1Clone.getCurrentPoint();
      path1Clone.closePath();
      Point2D currentPoint1End = path1Clone.getCurrentPoint();
      Path2D path2Clone = (Path2D) path2.clone();
      Point2D currentPoint2Start = path2Clone.getCurrentPoint();
      path2Clone.closePath();
      Point2D currentPoint2End = path2Clone.getCurrentPoint();
      if ((currentPoint1Start.getX() < currentPoint2Start.getX()
          || currentPoint1Start.getX() < currentPoint2End.getX())
          && (currentPoint1End.getX() < currentPoint2Start.getX()
          || currentPoint1End.getX() < currentPoint2End.getX())) {
        return -1;
      } else if ((currentPoint2Start.getX() < currentPoint1Start.getX()
          || currentPoint2Start.getX() < currentPoint1End.getX())
          && (currentPoint2End.getX() < currentPoint1Start.getX()
          || currentPoint2End.getX() < currentPoint1End.getX())) {
        return 1;
      } else {
        return 0;
      }

    });
    //printCutPath(cutPaths);
  }

  public Path2D organizeOrderCutInPath2D(Path2D path2D) {
    PathIterator iterator = path2D.getPathIterator(null);
    Vector<Path2D> listCutPaths = new Vector<>();
    Path2D currentPath = new Path2D.Double();
    for (PathIterator pi = iterator; !pi.isDone(); pi.next()) {
      double[] coord = new double[2];
      int type = pi.currentSegment(coord);
      if (type == PathIterator.SEG_MOVETO) {
        if (currentPath.getCurrentPoint() != null) {
          currentPath = organizePath(currentPath);
          listCutPaths.add(currentPath);
        }

        currentPath = new Path2D.Double();
        currentPath.moveTo(coord[0], coord[1]);
      } else if (type == PathIterator.SEG_LINETO) {
        currentPath.lineTo(coord[0], coord[1]);
      }
    }
    if (!listCutPaths.contains(currentPath)) {
      currentPath = organizePath(currentPath);
      listCutPaths.add(currentPath);
    }
    sortCutPath(listCutPaths);
    currentPath = new Path2D.Double();

    // Will sort each cut so that the exiting point of the cut is the closest from the gripper
    // compared to the entering point.
    // This will ensure that each piece to fall will fall into the slope
    Vector<Vector2> tempPath = new Vector<Vector2>();
    for (int i = 0; i< listCutPaths.size(); i++) {
      tempPath.clear();
      PathIterator pathIterator = listCutPaths.get(i).getPathIterator(null);
      for (PathIterator pi = pathIterator; !pi.isDone(); pi.next()) {
        double[] coord = new double[2];
        int type = pi.currentSegment(coord);
        tempPath.add(new Vector2(coord[0], coord[1]));
      }
      List<Vector2> orderedTempPath = new Vector<>();
      if(tempPath.getFirst().x < tempPath.getLast().x){
        orderedTempPath = tempPath.reversed();
      }else{
        orderedTempPath = tempPath.stream().toList();
      }
      listCutPaths.get(i).reset();

      for(Vector2 point : orderedTempPath){
        if(orderedTempPath.indexOf(point) == 0){
          listCutPaths.get(i).moveTo(point.x, point.y);
        }else{
          listCutPaths.get(i).lineTo(point.x, point.y);
        }
      }
    }

    currentPath = new Path2D.Double();

    for (int i = 0; i < listCutPaths.size(); i++) {
      if (i == 0) {
        currentPath.append(listCutPaths.get(0), false);
        continue;
      }
      Path2D pathPrevious = listCutPaths.get(i - 1);
      Path2D currentPathClone = (Path2D) listCutPaths.get(i)
          .clone();
      currentPathClone.closePath();

      //Adding the list of cuts to the currentPath list before returning it
      if (pathPrevious.getCurrentPoint()
          .getX() == currentPathClone.getCurrentPoint()
          .getX()
          && pathPrevious.getCurrentPoint()
          .getY() == currentPathClone.getCurrentPoint()
          .getY()) {

        // Fetching the currentPathClone.getCurrentPoint()'s type to check if it is a move to or a cut to
        double[] coordsTemp = new double[2];
        PathIterator pi2 = currentPathClone.getPathIterator(null);
        int typeCurrentPathClone = pi2.currentSegment(coordsTemp);

        // If the cutpath we want to add starts with a move to, we want to keep the double presence of the point in the cutpath :
        // one with the cut to and one with the move to. This is relevant for cases where a cutpath starts at the same point another stopped
        if ((typeCurrentPathClone == PathIterator.SEG_MOVETO)) {
          currentPath.append(listCutPaths.get(i), false);
        }
        else{
          System.out.println("Is this useful ?"); //This case might never happen but is kept as a safety
          currentPath.append(listCutPaths.get(i), true);
        }
      }
      else {
        currentPath.append(listCutPaths.get(i), false);
      }
    }
    return currentPath;

  }

  private Path2D organizePath(Path2D path) {
    int countMoveTo = 0;
    Point2D currentPoint = path.getCurrentPoint();
    Path2D result = new Path2D.Double();
    Vector<double[]> list = new Vector<>();
    for (PathIterator pi = path.getPathIterator(null); !pi.isDone(); pi.next()) {
      double[] coord = new double[2];
      int type = pi.currentSegment(coord);
      if (type == PathIterator.SEG_MOVETO) {
        if (currentPoint.getX() > coord[0]) {
          return path;
        }
        countMoveTo++;
      }
      list.add(coord);
      if (countMoveTo > 1) {
        throw new IllegalArgumentException("path argument must have just one Move To");
      }
    }
    for (int i = list.size() - 1; i >= 0; i--) {
      if (i == list.size() - 1) {
        result.moveTo(list.get(i)[0], list.get(i)[1]);
      } else {
        result.lineTo(list.get(i)[0], list.get(i)[1]);
      }
    }
    return result;

  }

  public Path2D transformPath2D(Path2D path2D, AffineTransform affineTransform) {
    Path2D result = (Path2D) path2D.clone();
    result.transform(affineTransform);
    return organizeOrderCutInPath2D(result);
  }

  public static void printCutPaths(Vector<Path2D> cutPaths){
    Iterator<Path2D> it = cutPaths.iterator();
    System.out.println("Cutpaths : ");
    while(it.hasNext()){
      printCutPath(it.next());
    }
  }

  public static void printCutPath(Path2D cutPath){
    System.out.println("Cutpath : ");
    for (PathIterator pi = cutPath.getPathIterator(null); !pi.isDone(); pi.next()) {
        double[] coords = new double[2];
        int type = pi.currentSegment(coords);
        System.out.println(((type == 1)? "Cut to : " : "Move to : ") + "[" + coords[0] + ", " + coords[1] + "]");
      }
  }

  /**
   * Used to check if subbit is valid by checking if the subbit has no cut on the bit's edge.
   * Uses the subbit's area because the subbit's area sometimes doesn't match it's cutpath.
   * This mismatch is due to the list of area not being ordered correctly with encased areas.
   *
   * @param area
   * @return
   */
  public static boolean inaccessibleCutpath(Area area){
    for (PathIterator pi = area.getPathIterator(null); !pi.isDone(); pi.next()) {
      double[] coords = new double[2];
      int type = pi.currentSegment(coords);
      if (coords[0] >= (CraftConfig.lengthFull/2) - 0.05 ||
              coords[0] <= (-CraftConfig.lengthFull/2) + 0.05 ||
              coords[1] >= (CraftConfig.bitWidth/2) - 0.05 ||
              coords[1] <= (-CraftConfig.bitWidth/2) + 0.05){
        return false;
      }
    }
    return true;
  }

  public static void printCutArea(Area area){
    System.out.println("Area : ");
    for (PathIterator pi = area.getPathIterator(null); !pi.isDone(); pi.next()) {
      double[] coords = new double[2];
      int type = pi.currentSegment(coords);
      System.out.println(((type == 1)? "Cut to : " : "Move to : ") + "[" + coords[0] + ", " + coords[1] + "]");
    }
  }


  /**
   * In order to have a coherent cutpath for each shapes, the first point of the first segment
   * must be accessible. That is to say that the first point must be on the edge of the uncut bit.
   *
   * @param polygons
   * @return
   */
  private Vector<Vector<Segment2D>> startCutpathsWithAccessiblePoint(Vector<Vector<Segment2D>> polygons){



    Vector<Vector<Segment2D>> accessibleCutpathsPolygons = new Vector<Vector<Segment2D>>();

    Iterator<Vector<Segment2D>> it = polygons.iterator();
    Vector<Segment2D> currentCutpath = new Vector<Segment2D>();
    Iterator<Segment2D> itSeg;
    Segment2D currentSegment;
    int indexOfFirstSegment = -1;

    while(it.hasNext()){
      currentCutpath = it.next();
      itSeg = currentCutpath.iterator();

      //System.out.println(currentCutpath);
      //Gets the segment which should be the first
      while (itSeg.hasNext()){
        currentSegment = itSeg.next();
        if(currentSegment.start.x >= (CraftConfig.lengthFull/2) - 0.05 ||
                currentSegment.start.x <= (-CraftConfig.lengthFull/2) + 0.05 ||
                currentSegment.start.y >= (CraftConfig.bitWidth/2) - 0.05 ||
                currentSegment.start.y <= (-CraftConfig.bitWidth/2) + 0.05){
          indexOfFirstSegment = currentCutpath.indexOf(currentSegment);
          //System.out.println("Index of first segment = " + indexOfFirstSegment);
          break;
        }
      }
      if(indexOfFirstSegment == -1){
        Logger.warning("No accessible point in this shape, shape will be invalid");
        //The inaccessible subbit will later be detected as an invalid subbit thanks to CutPathCalc.inaccessibleCutpath()
        accessibleCutpathsPolygons.add(currentCutpath);
        continue;
      }
      //Shifts the list of segments to have the accessible segment in the first position

      accessibleCutpathsPolygons.add(shifted(currentCutpath, -indexOfFirstSegment));
      //System.out.println(accessibleCutpathsPolygons.getLast());
      indexOfFirstSegment = -1;
    }

    return accessibleCutpathsPolygons;
  }

  // Source - https://stackoverflow.com/a/37065789
  // Posted by Andreas
  // Retrieved 2026-11-27, License - CC BY-SA 3.0

  public static <E> Vector<E> shifted(Vector<E> input, int amount) {
    if (input.isEmpty())
      return new Vector<>();
    int shift = (amount % input.size() + input.size()) % input.size();
    if (shift == 0)
      return new Vector<>(input);
    Vector<E> v = new Vector<>(input.size());
    v.addAll(input.subList(input.size() - shift, input.size()));
    v.addAll(input.subList(0, input.size() - shift));
    return v;
  }

}
