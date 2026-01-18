package Utils;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CollectionUtils {

	public static boolean compare2DListsIgnoreOrder(List<List<String>> list1, List<List<String>> list2) {

		if (list1.size() != list2.size())
			return false;

		Set<Set<String>> set1 = new HashSet<>();
		Set<Set<String>> set2 = new HashSet<>();

		for (List<String> row : list1) {
			set1.add(new HashSet<>(row));
		}

		for (List<String> row : list2) {
			set2.add(new HashSet<>(row));
		}

		return set1.equals(set2);
	}

}
