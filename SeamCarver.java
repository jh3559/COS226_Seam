import edu.princeton.cs.algs4.Picture;
import edu.princeton.cs.algs4.StdOut;

public class SeamCarver {
    // height of the picture
    private int height;
    // width of the picture
    private int width;
    // stores RGB for the picture
    private int[] rgb;

    // create a seam carver object based on the given picture
    public SeamCarver(Picture picture) {
        nullCheck(picture);
        height = picture.height();
        width = picture.width();
        rgb = new int[width * height];

        // record all RGB values
        for (int j = 0; j < height; j++) {
            for (int i = 0; i < width; i++) {
                rgb[conversion(i, j)] = picture.getRGB(i, j);
            }
        }
    }

    // check whether argument is null
    private static void nullCheck(Object input) {
        if (input == null) throw new IllegalArgumentException("argument is null");
    }

    // check whether coordinates are within range
    private void rangeCheck(int x, int y) {
        if (x >= width || x < 0 || y >= height || y < 0)
            throw new IllegalArgumentException("coordinates out of range");
    }

    // helper method that converts rgb to color and calculate difference squared
    private int esquared(int rgb1, int rgb2) {
        int r = ((rgb1 >> 16) & 0xFF) - ((rgb2 >> 16) & 0xFF);
        int g = ((rgb1 >> 8) & 0xFF) - ((rgb2 >> 8) & 0xFF);
        int b = ((rgb1) & 0xFF) - ((rgb2) & 0xFF);
        return b * b + r * r + g * g;
    }

    // check if adjacent entries are connected and if the entries are within bounds
    private static void seamCheck(int[] seam, int upperbound) {
        int prev = seam[0];
        for (int val : seam) {
            if (val < 0 || val >= upperbound) {
                throw new IllegalArgumentException("seam entry out of bounds");
            }
            if (Math.abs(val - prev) > 1) {     // cannot differ by more than 1
                throw new IllegalArgumentException("seam disconnected");
            }
            prev = val;
        }
    }

    // convert 2d entry into 1d
    private int conversion(int x, int y) {
        return y * width + x;
    }

    // compose current picture based on rgb values
    public Picture picture() {
        Picture result = new Picture(width, height);
        for (int j = 0; j < height; j++) {
            for (int i = 0; i < width; i++) {
                result.setRGB(i, j, rgb[conversion(i, j)]);
            }
        }
        return result;
    }

    // width of current picture
    public int width() {
        return width;
    }

    // height of current picture
    public int height() {
        return height;
    }

    // energy of pixel at column x and row y
    public double energy(int x, int y) {
        rangeCheck(x, y);
        // using remainders to handle wrapping around
        int leftindex = (x - 1 + width) % width;
        int rightindex = (x + 1) % width;

        int left = rgb[conversion(leftindex, y)];
        int right = rgb[conversion(rightindex, y)];

        // similar logic
        int upindex = (y - 1 + height) % height;
        int downindex = (y + 1) % height;

        int up = rgb[conversion(x, upindex)];
        int down = rgb[conversion(x, downindex)];

        return Math.sqrt(esquared(left, right) + esquared(up, down));
    }

    // sequence of indices for horizontal seam
    public int[] findHorizontalSeam() {
        // initialize output array and reference arrays
        int[] result = new int[width];
        double[] distTo = new double[width * height];
        int[] edgeTo = new int[width * height];

        // traverse by cols to perform dynamic programing
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                horrepetition(i, j, edgeTo, distTo);
            }
        }

        // iterate through last col to find min dist pixel
        int end = -1;
        double min = Double.POSITIVE_INFINITY;
        for (int j = 0; j < height; j++) {
            double current = distTo[conversion(width - 1, j)];
            if (current < min) {
                min = current;
                end = j;
            }
        }

        // trace the edgeTo array backwards and record as output
        result[width - 1] = end;
        for (int i = width - 1; i > 0; i--) {
            result[i - 1] = edgeTo[conversion(i, result[i])] / width;
        }
        return result;
    }

    // helper method that does every iteration of dynamic programming
    private void horrepetition(int x, int y, int[] edgeTo, double[] distTo) {
        int index = conversion(x, y);
        // if in the first col, distance is the energy
        if (x == 0) {
            edgeTo[index] = -1; // arbitrary number indicating left col status
            distTo[index] = energy(x, y);
            return;
        }

        // look through three possible parents to determine which is the shortest
        double min = distTo[conversion(x - 1, y)];  // initialize to left pixel
        int edge = 0;
        if (y > 0) {    // no top left check if in top row
            double current = distTo[conversion(x - 1, y - 1)];
            if (current < min) {
                min = current;
                edge = -1;
            }
        }
        if (y < height - 1) {   // no bottom left check if in bottom row
            double current = distTo[conversion(x - 1, y + 1)];
            if (current < min) {
                min = current;
                edge = 1;
            }
        }

        // set edge and distance according to connection of min distance
        edgeTo[index] = conversion(x - 1, y + edge);
        distTo[index] = min + energy(x, y);
    }

    // sequence of indices for vertical seam
    public int[] findVerticalSeam() {
        // initialize output array and reference arrays
        int[] result = new int[height];
        double[] distTo = new double[width * height];
        int[] edgeTo = new int[width * height];

        // traverse by rows to perform dynamic programing
        for (int j = 0; j < height; j++) {
            for (int i = 0; i < width; i++) {
                verrepetition(i, j, edgeTo, distTo);
            }
        }

        // iterate through last row to find min dist pixel
        int end = -1;
        double min = Double.POSITIVE_INFINITY;
        for (int i = 0; i < width; i++) {
            double current = distTo[conversion(i, height - 1)];
            if (current < min) {
                min = current;
                end = i;
            }
        }

        // trace the edgeTo array backwards and record as output
        result[height - 1] = end;
        for (int j = height - 1; j > 0; j--) {
            result[j - 1] = edgeTo[conversion(result[j], j)] % width;
        }
        return result;
    }

    // ideally could have used transpose, but that seems to be more time-consuming
    private void verrepetition(int x, int y, int[] edgeTo, double[] distTo) {
        int index = conversion(x, y);
        // if in the first row, distance is the energy
        if (y == 0) {
            edgeTo[index] = -1; // arbitrary number indicating top row status
            distTo[index] = energy(x, y);
            return;
        }

        // look through three possible parents to determine which is the shortest
        double min = distTo[conversion(x, y - 1)];  // initialize to top pixel
        int edge = 0;
        if (x > 0) {    // no top left check if in left col
            double current = distTo[conversion(x - 1, y - 1)];
            if (current < min) {
                min = current;
                edge = -1;
            }
        }
        if (x < width - 1) {   // no top right check if in right col
            double current = distTo[conversion(x + 1, y - 1)];
            if (current < min) {
                min = current;
                edge = 1;
            }
        }

        // set edge and distance according to connection of min distance
        edgeTo[index] = conversion(x + edge, y - 1);
        distTo[index] = min + energy(x, y);
    }

    // remove horizontal seam from current picture
    public void removeHorizontalSeam(int[] seam) {
        // argument validation
        nullCheck(seam);
        if (height == 1) throw new IllegalArgumentException("image at height 1");
        if (seam.length != width) throw new IllegalArgumentException("wrong width");
        seamCheck(seam, height);

        // decrement height, initialize new rgb array to replace old array
        height--;
        int[] newrgb = new int[width * height];

        // skip pixels in the seam, copy the rest
        for (int i = 0; i < width; i++) {   // traverse every column
            for (int j = 0; j < height; j++) {
                if (j < seam[i]) {
                    newrgb[conversion(i, j)] = rgb[conversion(i, j)];
                }
                else {
                    newrgb[conversion(i, j)] = rgb[conversion(i, j + 1)];
                }
            }
        }

        // update rgb
        rgb = newrgb;
    }

    // remove vertical seam from current picture
    public void removeVerticalSeam(int[] seam) {
        // argument validation
        nullCheck(seam);
        if (width == 1) throw new IllegalArgumentException("image at width 1");
        if (seam.length != height) throw new IllegalArgumentException("wrong height");
        seamCheck(seam, width);

        // initialize new rgb array to replace old array
        int newwidth = width - 1;
        int[] newrgb = new int[newwidth * height];

        // skip pixels in the seam, copy the rest
        for (int j = 0; j < height; j++) {  // traverse every row
            for (int i = 0; i < newwidth; i++) {
                if (i < seam[j]) {
                    // cannot use conversion because it's based on width and the widths
                    // here are different
                    newrgb[j * newwidth + i] = rgb[conversion(i, j)];
                }
                else {
                    newrgb[j * newwidth + i] = rgb[conversion(i + 1, j)];
                }
            }
        }

        // update rgb and width (a bit different from horizontal due to conversion)
        width = newwidth;
        rgb = newrgb;
    }

    //  unit testing (required)
    public static void main(String[] args) {
        Picture testpic = new Picture("3x7.png");
        SeamCarver test = new SeamCarver(testpic);
        StdOut.println("Test 1: energy()---should print 212.11");
        StdOut.println("Test 1: energy()---      prints " + test.energy(0, 0));

        StdOut.println("Test 2: height()---should print 7");
        StdOut.println("Test 2: height()---      prints " + test.height());

        StdOut.println("Test 3: width()---should print 3");
        StdOut.println("Test 3: width()---      prints " + test.width());

        StdOut.println("Test 4: picture()---should draw 3x7.png");
        test.picture().show();

        StdOut.println("Test 5: findVerticalSeam()---refer to related file");

        for (int val : test.findVerticalSeam()) {
            StdOut.println(val);
        }

        StdOut.println("Test 6: findHorizontalSeam()---refer to related file");
        for (int val : test.findHorizontalSeam()) {
            StdOut.println(val);
        }

        StdOut.println("Test 7: removeVerticalSeam()---refer to related file, pick "
                               + "pts and calculate expected values of energy");
        test.removeVerticalSeam(test.findVerticalSeam());
        for (int j = 0; j < test.height(); j++) {
            StdOut.println();
            for (int i = 0; i < test.width(); i++) {
                StdOut.print(test.energy(i, j));
                StdOut.print(" ");
            }
        }
        StdOut.println();

        StdOut.println("Test 8: removeHorizontalSeam()---refer to related file, pick "
                               + "pts and calculate expected values of energy");
        SeamCarver test8 = new SeamCarver(new Picture("3x7.png"));
        test8.removeHorizontalSeam(test8.findHorizontalSeam());
        for (int j = 0; j < test8.height(); j++) {
            StdOut.println();
            for (int i = 0; i < test8.width(); i++) {
                StdOut.print(test8.energy(i, j));
                StdOut.print(" ");
            }
        }
        StdOut.println();
    }
}
